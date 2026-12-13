import shutil
import subprocess
from pathlib import Path


ORIGINAL_FILE = Path("proj/src/BankingSystemCodePackage.java")
BACKUP_FILE = Path("proj/src/BankingSystemCodePackage.java.bak")
MUTANTS_DIR = Path("proj/src/mutants")  
TEST_FILE = Path("proj/src/WhiteTests.java")

JUNIT_JAR = Path("lib/junit-platform-console-standalone-6.1.3.jar")

OUT_DIR = Path("bin")

OUT_DIR.mkdir(exist_ok=True)

def run_tests():
    cmd = (
        f'javac -cp "{JUNIT_JAR}" -d "{OUT_DIR}" "{ORIGINAL_FILE}" "{TEST_FILE}" && '
        f'java -jar "{JUNIT_JAR}" execute --class-path "{OUT_DIR}" --scan-class-path'
    )
    return subprocess.run(
        cmd,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
        shell=True
    )


shutil.copyfile(ORIGINAL_FILE, BACKUP_FILE)
killed = 0
survived = 0


for i in range(1, 26):
    mutant_file = MUTANTS_DIR / f"m{i}.java"
    if not mutant_file.exists():
        print(f"m{i}.java: MISSING")
        continue

    shutil.copyfile(mutant_file, ORIGINAL_FILE)

    result = run_tests()
    if result.returncode != 0:
        print(f"m{i}.java: KILLED")
        killed += 1
    else:
        print(f"m{i}.java: SURVIVED")
        survived += 1


shutil.copyfile(BACKUP_FILE, ORIGINAL_FILE)
BACKUP_FILE.unlink()

total = killed + survived
score = (killed / total * 100) if total > 0 else 0
print(f"\nSummary: {killed}/{total} Killed | Mutation Score: {score:.1f}%")
