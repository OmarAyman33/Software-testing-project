import subprocess
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path

# Paths are based on this file's location, so the script runs from any folder
SRC = Path(__file__).resolve().parent
JUNIT = SRC.parent.parent / "lib/junit-platform-console-standalone-6.1.3.jar"
SUITES = ["WhiteTests", "BlackTests", "State_testing"]


def failed_tests(source):
    #Run all suites against a source file. Returns None if it does not compile
    # Build in a temporary folder so the real source file is never touched
    with tempfile.TemporaryDirectory() as out:
        # Compile the given code together with the three test suites
        tests = [SRC / f"{suite}.java" for suite in SUITES]
        compiled = subprocess.run(["javac", "-cp", JUNIT, "-d", out, source, *tests],
                                  capture_output=True)
        if compiled.returncode != 0:
            return None

        # Run the suites by name (a class path scan would skip State_testing)
        # JUnit writes the results to an XML report in the same folder
        subprocess.run(["java", "-jar", JUNIT, "execute", "--class-path", out, "--reports-dir", out,
                        *[f"--select-class={suite}" for suite in SUITES]], capture_output=True)
        # Collect (suite, test name) for every test that failed or crashed
        report = ET.parse(Path(out, "TEST-junit-jupiter.xml"))
        return {(test.get("classname"), test.get("name")) for test in report.iter("testcase")
                if test.find("failure") is not None or test.find("error") is not None}


# Tests that already fail on the original code cannot kill a mutant
baseline = failed_tests(SRC / "BankingSystemCodePackage.java")
if baseline is None:
    raise SystemExit("The original code does not compile")
print(f"{len(baseline)} tests already fail on the original code (ignored)\n")

# Find M1.java, M2.java, ... and sort them by number (so M10 comes after M9)
mutants = sorted(SRC.glob("mutants/M*.java"), key=lambda file: int(file.stem[1:]))
killed = {suite: 0 for suite in SUITES}  # mutants killed by each suite
total = 0  # mutants that compiled

for mutant in mutants:
    failed = failed_tests(mutant)
    # A mutant that does not compile is left out of the score
    if failed is None:
        print(f"{mutant.stem}: INVALID (does not compile)")
        continue
    total += 1
    # A suite kills the mutant if any of its tests fails here but passed on the original
    killers = {suite for suite, _ in failed - baseline}
    print(f"{mutant.stem}:")
    for suite in SUITES:
        killed[suite] += suite in killers
        print(f"  {suite}: {'KILLED' if suite in killers else 'SURVIVED'}")

# Mutation score = 100 * killed / total, for each suite on its own
print("\nMutation score per suite:")
for suite in SUITES:
    print(f"  {suite}: {killed[suite]}/{total} Killed | {100 * killed[suite] / max(total, 1):.1f}%")
