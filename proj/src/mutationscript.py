import subprocess
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path

# Paths are based on this file's location, so the script runs from any folder
SRC = Path(__file__).resolve().parent
JUNIT = SRC.parent.parent / "lib/junit-platform-console-standalone-6.1.3.jar"
SUITES = ["WhiteTests", "BlackTests", "State_testing"]


def failed_tests(source):
    # Run all suites against a source file. Returns None if it does not compile
    # Build in a temporary folder so the real source file is never touched
    with tempfile.TemporaryDirectory() as out:
        # Compile the given code together with the three test suites
        tests = [SRC / f"{suite}.java" for suite in SUITES]
        if subprocess.run(["javac", "-cp", JUNIT, "-d", out, source, *tests], capture_output=True).returncode:
            return None

        # Run the suites by name (a class path scan would skip State_testing)
        # JUnit writes the results to an XML report in the same folder
        subprocess.run(["java", "-jar", JUNIT, "execute", "--class-path", out, "--reports-dir", out,
                        *[f"--select-class={suite}" for suite in SUITES]], capture_output=True)

        # Collect every test that failed or crashed, as Suite.testName
        report = ET.parse(Path(out, "TEST-junit-jupiter.xml"))
        failed = report.findall(".//testcase[failure]") + report.findall(".//testcase[error]")
        return {f"{test.get('classname')}.{test.get('name').removesuffix('()')}" for test in failed}


# Tests that already fail on the original code cannot kill a mutant
baseline = failed_tests(SRC / "BankingSystemCodePackage.java")
if baseline is None:
    raise SystemExit("The original code does not compile")
print(f"{len(baseline)} tests already fail on the original code (ignored)\n")

killed = total = 0  # total counts only mutants that compiled

# Find M1.java, M2.java, ... and sort them by number (so M10 comes after M9)
for mutant in sorted(SRC.glob("mutants/M*.java"), key=lambda file: int(file.stem[1:])):
    failed = failed_tests(mutant)
    # A mutant that does not compile is left out of the score
    if failed is None:
        print(f"{mutant.stem}: INVALID (does not compile)")
        continue
    total += 1
    # The mutant is killed if any test fails here but passed on the original
    killers = sorted(failed - baseline)
    if killers:
        killed += 1
        print(f"{mutant.stem}: KILLED by {', '.join(killers)}")
    else:
        print(f"{mutant.stem}: SURVIVED")

# Mutation score = 100 * killed / total, all suites combined
print(f"\nSummary: {killed}/{total} Killed | Mutation Score: {100 * killed / total:.1f}%")
