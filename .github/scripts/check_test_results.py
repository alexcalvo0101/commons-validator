# Licensed to the Apache Software Foundation (ASF) under one or more
# contributor license agreements.  See the NOTICE file distributed with
# this work for additional information regarding copyright ownership.
# The ASF licenses this file to You under the Apache License, Version 2.0
# (the "License"); you may not use this file except in compliance with
# the License.  You may obtain a copy of the License at
#
#      https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

"""Checks the E+O run of the project workflow (.github/workflows/project-tests.yml).

Maven runs with -Dmaven.test.failure.ignore=true so that JaCoCo always writes its report. Because of that, Maven
alone would always finish green. This script decides the result instead:

  * the job passes if the only failing tests are the ones that reveal a confirmed fault (docs/faults.md);
  * the job fails if any other test fails, or if there are no test reports.

It also writes a summary (tests, failing tests, coverage of the six classes) to the GitHub job summary.

Usage: python3 check_test_results.py <surefire-reports dir> <jacoco.csv>
"""

import csv
import glob
import os
import sys
import xml.etree.ElementTree as ET

# Tests that fail on purpose: they reveal confirmed fault INET-1, InetAddressValidator.isValid(null) throws a
# NullPointerException (docs/faults.md). Format: <test class simple name>.<surefire test name>
KNOWN_FAULTS = {
    "InetAddressValidatorIspEccTest.isValid(String, boolean, String)[5]": "INET-1",
    "InetAddressValidatorIspBccTest.isValid(String, boolean, String)[2]": "INET-1",
    "InetAddressValidatorIspPwcTest.isValid(String, boolean, String)[17]": "INET-1",
}

CLASSES = ["EmailValidator", "InetAddressValidator", "CreditCardValidator",
           "IBANValidator", "ISBNValidator", "DateValidator"]
PACKAGE = "org.apache.commons.validator.routines"


def read_surefire(folder):
    """Returns (number of tests, number of skipped tests, {failing test id: first line of the message})."""
    tests = skipped = 0
    failing = {}
    for path in sorted(glob.glob(os.path.join(folder, "TEST-*.xml"))):
        suite = ET.parse(path).getroot()
        tests += int(suite.get("tests", 0))
        skipped += int(suite.get("skipped", 0))
        for case in suite.iter("testcase"):
            problem = case.find("failure")
            if problem is None:
                problem = case.find("error")
            if problem is not None:
                test_id = case.get("classname").rsplit(".", 1)[-1] + "." + case.get("name")
                message = (problem.get("message") or problem.get("type") or "").splitlines()
                failing[test_id] = message[0] if message else ""
    return tests, skipped, failing


def read_coverage(jacoco_csv):
    """Returns {class: (line %, branch %)} for the outer class rows of the six classes."""
    coverage = {}
    with open(jacoco_csv, newline="", encoding="utf-8") as f:
        for row in csv.DictReader(f):
            if row["PACKAGE"] == PACKAGE and row["CLASS"] in CLASSES:
                lc, lm = int(row["LINE_COVERED"]), int(row["LINE_MISSED"])
                bc, bm = int(row["BRANCH_COVERED"]), int(row["BRANCH_MISSED"])
                coverage[row["CLASS"]] = (100.0 * lc / (lc + lm), 100.0 * bc / (bc + bm))
    return coverage


def main():
    if len(sys.argv) != 3:
        print(__doc__)
        return 2
    surefire_dir, jacoco_csv = sys.argv[1], sys.argv[2]

    tests, skipped, failing = read_surefire(surefire_dir)
    if tests == 0:
        print("::error::No surefire test reports found in " + surefire_dir)
        return 1
    unexpected = sorted(t for t in failing if t not in KNOWN_FAULTS)
    known = sorted(t for t in failing if t in KNOWN_FAULTS)
    fixed = sorted(t for t in KNOWN_FAULTS if t not in failing)

    lines = ["## E+O test run", "",
             "Tests run: **%d** (skipped: %d), failing: **%d** (known faults: %d, unexpected: %d)"
             % (tests, skipped, len(failing), len(known), len(unexpected)), ""]
    if os.path.exists(jacoco_csv):
        coverage = read_coverage(jacoco_csv)
        lines += ["### JaCoCo coverage (E+O)", "", "| Class | Line % | Branch % |", "| --- | --- | --- |"]
        lines += ["| %s | %.2f%% | %.2f%% |" % (c, coverage[c][0], coverage[c][1]) for c in CLASSES if c in coverage]
        lines.append("")
    else:
        lines += ["JaCoCo report not found: " + jacoco_csv, ""]
    if failing:
        lines += ["### Failing tests", "", "| Test | Status | Message |", "| --- | --- | --- |"]
        for test_id in known + unexpected:
            status = "known fault " + KNOWN_FAULTS[test_id] if test_id in KNOWN_FAULTS else "**UNEXPECTED**"
            lines.append("| `%s` | %s | %s |" % (test_id, status, failing[test_id].replace("|", "\\|")))
        lines.append("")

    report = "\n".join(lines)
    print(report)
    summary_file = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_file:
        with open(summary_file, "a", encoding="utf-8") as f:
            f.write(report + "\n")

    for test_id in fixed:
        # A known fault that no longer fails is not an error, but someone must update docs/faults.md.
        print("::warning::Test of a known fault now passes (update docs/faults.md and KNOWN_FAULTS): " + test_id)
    for test_id in unexpected:
        print("::error::Unexpected failing test: %s: %s" % (test_id, failing[test_id]))
    return 1 if unexpected else 0


if __name__ == "__main__":
    sys.exit(main())
