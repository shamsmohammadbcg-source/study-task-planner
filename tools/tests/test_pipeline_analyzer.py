import io
import unittest
from contextlib import redirect_stdout

from tools.pipeline_analyzer import analyze


class TestPipelineAnalyzer(unittest.TestCase):

    def run_analysis(self, log):
        output = io.StringIO()

        with redirect_stdout(output):
            analyze(log)

        return output.getvalue()

    def test_successful_build(self):
        log = "[INFO] BUILD SUCCESS"
        result = self.run_analysis(log)
        self.assertIn("Build status: SUCCESS", result)
        self.assertIn("No build failure detected", result)

    def test_compilation_failure(self):
        log = """
[ERROR] COMPILATION ERROR
[INFO] BUILD FAILURE
"""
        result = self.run_analysis(log)
        self.assertIn("Build status: FAILURE", result)
        self.assertIn("Compilation failure", result)

    def test_dependency_failure(self):
        log = """
[ERROR] Could not resolve dependencies
[INFO] BUILD FAILURE
"""
        result = self.run_analysis(log)
        self.assertIn("Build status: FAILURE", result)
        self.assertIn("Dependency resolution failure", result)

    def test_test_failure(self):
        log = """
[ERROR] There are test failures
[INFO] BUILD FAILURE
"""
        result = self.run_analysis(log)
        self.assertIn("Build status: FAILURE", result)
        self.assertIn("Diagnosis: Test failure", result)

    def test_incomplete_log(self):
        result = self.run_analysis("Build interrupted")
        self.assertIn("Build status: UNKNOWN", result)

    def test_metrics_extraction(self):
        log = """
[INFO] Downloaded from central: example.jar
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] Total time: 7.723 s
[INFO] BUILD SUCCESS
"""
        result = self.run_analysis(log)
        self.assertIn("Tests: 3", result)
        self.assertIn("Maven duration: 7.723 s", result)
        self.assertIn("Dependency downloads: 1", result)


if __name__ == "__main__":
    unittest.main()
