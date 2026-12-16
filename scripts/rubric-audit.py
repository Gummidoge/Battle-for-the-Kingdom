#!/usr/bin/env python3
"""Audit Battle for the Kingdom against its supplied 2026 project requirements.
Run at repository root: bash scripts/run-rubric-audit.sh
Does not modify production files or automatically commit anything.
"""
import pathlib, re, subprocess, tempfile, sys
ROOT=pathlib.Path(__file__).resolve().parent.parent
checks=[]

def mark(status, section, claim, detail=''):
    checks.append((status,section,claim,detail))
    line=f'{status:6} | {section:6} | {claim}'
    if detail: line+=' — '+detail
    print(line)

def read(path):
    p=ROOT/path
    return p.read_text(errors='replace') if p.is_file() else ''

def run(command, timeout=90):
    try:
        p=subprocess.run(command,cwd=ROOT,text=True,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=timeout)
        return p.returncode,p.stdout
    except Exception as ex: return 124,str(ex)

print('\nBATTLE FOR THE KINGDOM — RUBRIC AUDIT')
print('Based on Battle_for_the_Kingdom_Java_Project_Formatted.pdf (sections 3–16)')
print('This audit checks only requirements that can reasonably be automated.\n')

# Required source and structure
for path,section in [('src/model/Warrior.java','§4'),('src/model/Archer.java','§4'),('src/model/Mage.java','§4'),('src/service/GameManager.java','§7'),('src/service/CombatController.java','§6'),('src/service/InventoryManager.java','§8'),('src/app/ConsoleGame.java','§9'),('src/app/Main.java','§9'),('src/exception/InvalidMoveException.java','§10'),('src/exception/InvalidActionException.java','§10')]:
    mark('PASS' if (ROOT/path).is_file() else 'FAIL', section, 'Required file: '+path)

java_files=list((ROOT/'src').rglob('*.java')) if (ROOT/'src').exists() else []
contents={p:p.read_text(errors='replace') for p in java_files}
interfaces=[]
for p,s in contents.items():
    for match in re.finditer(r'(?m)^\s*(?:public\s+)?interface\s+(\w+)',s):
        interfaces.append((str(p.relative_to(ROOT)),match.group(1)))
mark('PASS' if interfaces else 'FAIL','§11','Meaningful declared Java interface',
     ', '.join(f'{name} ({path})' for path,name in interfaces) if interfaces else 'No Java interface declaration found in src/. Abstract classes alone do not meet this criterion.')
for clazz in ['Character','Item','Tile']:
    path=ROOT/'src'/'model'/f'{clazz}.java'
    mark('PASS' if path.is_file() and re.search(r'\babstract\s+class\s+'+clazz+r'\b',read(path.relative_to(ROOT))) else 'FAIL','§11','Abstract base class '+clazz)
for name in ['Warrior','Archer','Mage']:
    path=pathlib.Path(f'src/model/{name}.java')
    mark('PASS' if re.search(r'\bclass\s+'+name+r'\s+extends\s+Character\b',read(path)) else 'FAIL','§11',name+' inherits Character')

# Console UI checks: this is explicitly required, Swing is not a replacement
console=read(pathlib.Path('src/app/ConsoleGame.java'))
for command in ['select','move','attack','special','defend','potion','transfer','end','pass','quit','board','status']:
    present=bool(re.search(r'case\s+"'+command+r'"\s*:',console))
    mark('PASS' if present else 'FAIL','§9','Console command '+command)
main=read(pathlib.Path('src/app/Main.java'))
mark('PASS' if 'new ConsoleGame' in main or 'ConsoleGame(' in main else 'FAIL','§9','Main launches playable console game')
turn=bool(re.search(r'\b(turnNumber|turnCount|currentTurn|getTurnNumber|getTurnCount)\b',console+read(pathlib.Path('src/service/GameManager.java')),re.I))
mark('PASS' if turn else 'FAIL','§9','Current turn NUMBER tracked/displayed','Rubric explicitly requires current player AND turn number.')

# Docs/hand-off
readme=read(pathlib.Path('README.md'))
mark('PASS' if readme.strip() else 'FAIL','§16','README exists')
for topic,pattern in [('run instructions',r'(?i)(bash\s+scripts/run-game\.sh|java\s+.*app\.Main|bash\s+scripts/run-visual-game\.sh)'),
                      ('testing instructions',r'(?i)(run-.*test|automated test|testing approach)'),
                      ('team responsibilities',r'(?i)(team members|contributions|responsibilities)'),
                      ('architecture',r'(?i)(architecture|design decisions|class design)'),
                      ('known limitations',r'(?i)(known limitations|limitations)')]:
    mark('PASS' if re.search(pattern,readme) else 'FAIL','§16','README '+topic)
mark('PASS' if (ROOT/'docs/UML.pdf').is_file() else 'FAIL','§13','UML PDF exists')
mark('REVIEW','§13','Final UML accurately matches merged source','Must check the diagram visually; file presence is not enough.')
mark('REVIEW','§16','OOP concepts report','Must explain each required OOP concept and reference classes/methods.')
mark('REVIEW','§16','Presentation/live demo and participation','Human verification required.')
mark('REVIEW','§12','Each member technical contributions and PR reviews','Git history/PR reviews require human or GitHub verification.')
mark('REVIEW','§11','Interface is meaningful and implemented','Once an interface exists, confirm it has meaningful implementation and use.')
mark('REVIEW','§11','Encapsulation, polymorphism, composition and resource management','Source indicators cannot fully prove design quality.')

# Behavior/contract checks compile against the real production sources
models=sorted((ROOT/'src/model').glob('*.java'))
services=sorted((ROOT/'src/service').glob('*.java'))
exceptions=sorted((ROOT/'src/exception').glob('*.java'))
apps=[ROOT/'src/app/Main.java',ROOT/'src/app/ConsoleGame.java']
apps=[p for p in apps if p.exists()]
test_file=ROOT/'tests/RubricGameplayTest.java'
if models and services and exceptions and test_file.is_file():
    with tempfile.TemporaryDirectory(prefix='bftk-rubric-') as tmp:
        c,o=run(['javac','-encoding','UTF-8','-d',tmp,*map(str,[*models,*services,*exceptions,*apps,test_file])],timeout=120)
        mark('PASS' if c==0 else 'FAIL','§14','Compile rubric gameplay tests',o[-900:] if c else '')
        if c==0:
            c,o=run(['java','-Djava.awt.headless=true','-cp',tmp,'RubricGameplayTest'],timeout=90)
            print('\n--- Rubric gameplay test output ---')
            print(o[-14000:])
            mark('PASS' if c==0 else 'FAIL','§14','Rubric gameplay test suite',
                 'See individual FAIL lines above.' if c else 'All gameplay contract checks passed.')
else:
    mark('FAIL','§14','Compile rubric gameplay tests','Missing production source directory or tests/RubricGameplayTest.java')

# Existing automated suites (not repeats of a human-run display)
for name in ['run-tests.sh','run-movement-tests.sh','run-real-movement-tests.sh','run-turn-movement-tests.sh','run-combat-tests.sh','run-game-manager-tests.sh','run-mage-tests.sh','run-console-smoke-test.sh','run-visual-tests.sh']:
    script=ROOT/'scripts'/name
    if script.is_file():
        code,out=run(['bash',str(script)],timeout=120)
        mark('PASS' if code==0 else 'FAIL','§14',name,(out[-500:]).replace('\n',' | ') if code else '')
    else:
        mark('REVIEW','§14',name,'Not in this checkout')

counts={s:sum(v[0]==s for v in checks) for s in ('PASS','FAIL','REVIEW')}
print('\n'+'='*65)
print('RUBRIC AUDIT: {PASS} passed, {FAIL} failed, {REVIEW} review items'.format(**counts))
print('FAIL = requirement missing/behavior incorrect; REVIEW = not fully automatable.')
print('IMPORTANT: This is a checklist, not a predicted course grade.')
report=ROOT/'rubric-audit-report.md'
with report.open('w') as f:
    f.write('# Battle for the Kingdom — Rubric audit\n\nBased on the supplied Java project PDF, sections 3–16. Not a grade.\n\n')
    f.write('| Status | Rubric | Requirement | Detail |\n|---|---|---|---|\n')
    for status,sec,claim,detail in checks:
        f.write('| {} | {} | {} | {} |\n'.format(status,sec,claim.replace('|','/'),detail.replace('|','/').replace('\n',' ')))
    f.write('\n**Summary:** {} PASS, {} FAIL, {} REVIEW.\n'.format(counts['PASS'],counts['FAIL'],counts['REVIEW']))
print('Report saved: rubric-audit-report.md (untracked; review before committing)')
sys.exit(1 if counts['FAIL'] else 0)
