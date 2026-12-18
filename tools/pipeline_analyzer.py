import argparse
import re
from pathlib import Path


def analyze(log):
    status_matches = re.findall(
        r"^\[INFO\]\s+BUILD (SUCCESS|FAILURE)\s*$",
        log, re.M
    )
    status = status_matches[-1] if status_matches else "UNKNOWN"

    summaries = re.findall(
        r"^\[INFO\]\s+Tests run: (\d+), Failures: (\d+), "
        r"Errors: (\d+), Skipped: (\d+)\s*$",
        log, re.M
    )

    totals = re.findall(
        r"^\[INFO\]\s+Total time:\s*(.+)$", log, re.M
    )

    downloads = len(re.findall(
        r"^\[INFO\] Downloaded from ", log, re.M
    ))

    print(f"Build status: {status}")
    print(f"Maven duration: {totals[-1] if totals else 'Unknown'}")
    print(f"Dependency downloads: {downloads}")

    failures = errors = 0

    if summaries:
        tests, failures, errors, skipped = map(int, summaries[-1])
        print(
            f"Tests: {tests} | Failures: {failures} | "
            f"Errors: {errors} | Skipped: {skipped}"
        )
    else:
        print("Test summary: unavailable")

    if status == "SUCCESS":
        print("Diagnosis: No build failure detected.")

    elif failures or errors or re.search(
        r"There are test failures", log, re.I
    ):
        print("Diagnosis: Test failure. Inspect Maven Surefire reports.")

    elif re.search(
        r"COMPILATION ERROR|Compilation failure", log, re.I
    ):
        print("Diagnosis: Compilation failure. Inspect compiler errors.")

    elif re.search(
        r"Could not resolve dependencies|Could not transfer artifact",
        log, re.I
    ):
        print("Diagnosis: Dependency resolution failure.")
        print("Check pom.xml and Maven repositories.")

    else:
        print("Diagnosis: Unclassified or incomplete build.")
        print("Inspect the full log.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(
        description="Diagnose Maven CI build logs"
    )
    parser.add_argument("log", type=Path)
    args = parser.parse_args()

    try:
        analyze(args.log.read_text(
            encoding="utf-8", errors="replace"
        ))
    except OSError as exc:
        parser.exit(2, f"Unable to read log: {exc}\n")
