// Compiles, runs API and UI tests as separate stages, then publishes JUnit and Allure results
// and Plot charts.
// Jenkins setup is described in README.md, section "Jenkins".

// Runs the Maven Wrapper on Linux and Windows agents.
def mvnw(String args) {
  if (isUnix()) {
    sh "./mvnw -B ${args}"
  } else {
    bat "mvnw.cmd -B ${args}"
  }
}

// Turns the TEST_IDS parameter ("TC-02, api-07") into a JUnit tag filter ("TC-02,API-07").
// ALL (any case) or an empty value means all tests and returns ''.
// Only letters, digits, hyphens and commas are allowed, so the value is safe in a shell.
def testIdsFilter() {
  String ids = (params.TEST_IDS ?: '').replaceAll(/\s/, '').toUpperCase()
  if (!(ids ==~ /[A-Z0-9,-]*/)) {
    error("TEST_IDS: use ALL or test IDs separated by commas, e.g. TC-02,API-07. Got: ${params.TEST_IDS}")
  }
  return (ids ==~ /(.*,)?ALL(,.*)?/) ? '' : ids
}

// Live Test Dashboard. Its server listens on this port on the Jenkins machine.
def dashboardUrl() {
  // 127.0.0.1, not localhost: the dashboard listens on IPv4 only, and Windows PowerShell
  // tries IPv6 (::1) first for localhost, so every check timed out.
  return 'http://127.0.0.1:8095'
}

// True when startDashboard() found the server running or started it.
def dashboardEnabled() {
  return env.DASHBOARD_READY == 'true'
}

// With DASHBOARD ticked, starts the server (java -jar DASHBOARD_JAR) if it is not running yet.
// JENKINS_NODE_COOKIE keeps Jenkins from stopping the server when the build ends, so the
// build's link keeps working. If the server does not start, the build runs without it.
// The jar path goes into a shell command, so only ordinary path characters are allowed.
def startDashboard() {
  if (!params.DASHBOARD) {
    return
  }
  String jar = params.DASHBOARD_JAR ?: ''
  if (!(jar ==~ /[A-Za-z0-9_:\\\/. -]+/)) {
    error("DASHBOARD_JAR: use a plain file path. Got: ${jar}")
  }
  if (!fileExists(jar)) {
    echo "Dashboard: jar not found at ${jar}. This build runs without the dashboard."
    return
  }
  int status
  withEnv([
      'JENKINS_NODE_COOKIE=dontKillMe',
      "DASHBOARD_URL=${dashboardUrl()}",
      "DASHBOARD_JAR_PATH=${jar}"]) {
    if (isUnix()) {
      status = sh(returnStatus: true, script: '''
        curl -sf "$DASHBOARD_URL/api/runs" > /dev/null && exit 0
        nohup java -jar "$DASHBOARD_JAR_PATH" > /dev/null 2>&1 &
        for i in $(seq 20); do
          sleep 0.5
          curl -sf "$DASHBOARD_URL/api/runs" > /dev/null && exit 0
        done
        exit 1
      ''')
    } else {
      status = powershell(returnStatus: true, script: '''
        function Test-Dashboard {
          try {
            Invoke-WebRequest "$env:DASHBOARD_URL/api/runs" -UseBasicParsing -TimeoutSec 2 | Out-Null
            return $true
          } catch {
            return $false
          }
        }
        if (Test-Dashboard) {
          exit 0
        }
        Start-Process java -ArgumentList '-jar', "`"$env:DASHBOARD_JAR_PATH`""
        for ($i = 0; $i -lt 20; $i++) {
          Start-Sleep -Milliseconds 500
          if (Test-Dashboard) {
            exit 0
          }
        }
        exit 1
      ''')
    }
  }
  if (status == 0) {
    env.DASHBOARD_READY = 'true'
  } else {
    echo "Dashboard: the server did not start at ${dashboardUrl()}. " +
        'This build runs without the dashboard.'
  }
}

// One ID for the whole build, so the API and UI stages appear together as one run.
def dashboardRunId() {
  String job = env.JOB_NAME.replaceAll(/[^A-Za-z0-9_-]/, '-')
  String shortJob = job.length() > 40 ? job.substring(0, 40) : job
  return "${shortJob}-${env.BUILD_NUMBER}"
}

def dashboardArgs() {
  if (!dashboardEnabled()) {
    return ''
  }
  String classpath = "\"-Dmaven.test.additionalClasspath=${params.DASHBOARD_JAR}\""
  return " ${classpath} -Ddashboard.run.id=${dashboardRunId()}"
}

// Adds the build's dashboard link to the build page and the Console Output.
def linkDashboard() {
  if (dashboardEnabled()) {
    String url = "${dashboardUrl()}/?run=${dashboardRunId()}"
    echo "Dashboard for this build: ${url}"
    currentBuild.description += " | <a href=\"${url}\">Dashboard</a>"
  }
}

// Failed tests must not stop the pipeline: the junit step marks the stage and the build UNSTABLE.
// With TEST_IDS set, a stage that has none of the selected tests runs nothing and stays green.
// With REPORT_PORTAL checked, results also go to ReportPortal as one launch per stage, tagged
// with the build number and the stage name. The agent reads the key from RP_API_KEY.
// THREADS, RERUN_FAILED and extraArgs come only from choice and boolean parameters, so they are
// safe in a shell.
def runTests(String filter, String stageName, String extraArgs = '') {
  long start = System.currentTimeMillis()
  String ids = testIdsFilter()
  String groups = ids ? " -Dgroups=${ids}" : ''
  String execution = " -Dthreads=${params.THREADS ?: '1'} -Dreruns=${reruns()}"
  String dashboard = dashboardArgs()
  String args =
      "test -Dtest=\"${filter}\"${groups}${execution} -Dmaven.test.failure.ignore=true${extraArgs}${dashboard}"
  if (params.REPORT_PORTAL) {
    withCredentials([string(credentialsId: 'rp-api-key', variable: 'RP_API_KEY')]) {
      String attributes = "build:${env.BUILD_NUMBER};stage:${stageName}"
      if (stageName == 'ui') {
        attributes += ";browser:${browser()}"
      }
      mvnw("${args} -Drp.enable=true \"-Drp.attributes=${attributes}\"")
    }
  } else {
    mvnw(args)
  }
  long seconds = (System.currentTimeMillis() - start) / 1000
  writePlotCsv("${stageName}-duration", stageName.toUpperCase(), "${seconds}")
}

// Publishes the stage's JUnit results and saves its test counts for the Plot charts.
def recordResults(String stageName, String reports) {
  def summary = junit testResults: reports, allowEmptyResults: true
  // Plot colours series by their order (red, green, blue), so Failed comes first.
  writePlotCsv(
      "${stageName}-tests",
      'Failed,Passed,Skipped',
      "${summary.failCount},${summary.passCount},${summary.skipCount}")
}

// Plot plugin input: the first line holds the series names, the second this build's values.
// Each build adds one point per series. Files go to target/plot, which Compile cleans.
def writePlotCsv(String name, String header, String values) {
  writeFile file: "target/plot/${name}.csv", text: "${header}\n${values}\n"
}

def csvSeries(String name) {
  return [
      file: "target/plot/${name}.csv",
      url: '',
      inclusionFlag: 'OFF',
      exclusionValues: '',
      displayTableFlag: false]
}

// Charts on the job page (Plots). Runs only for full runs (TEST_IDS = ALL), so every point
// counts the same tests. A series whose stage was skipped (SUITE) gets no point.
// csvFileName is the stored chart history: a new name starts the chart from zero (see README).
// keepRecords keeps the points of builds deleted by buildDiscarder, and without numBuilds the
// chart shows every build. Plot deletes the stored points of other builds for good.
def publishPlots() {
  plot group: 'Test results', title: 'API tests', style: 'line', yaxis: 'tests',
      keepRecords: true, csvFileName: 'plot-api-test-counts.csv',
      csvSeries: [csvSeries('api-tests')]
  plot group: 'Test results', title: 'UI tests', style: 'line', yaxis: 'tests',
      keepRecords: true, csvFileName: 'plot-ui-test-counts.csv',
      csvSeries: [csvSeries('ui-tests')]
  plot group: 'Test results', title: 'Stage duration', style: 'line', yaxis: 'seconds',
      keepRecords: true, csvFileName: 'plot-duration.csv',
      csvSeries: [csvSeries('api-duration'), csvSeries('ui-duration')]
}

// Parameters are empty in the first build after they are added, so each one has a default here.
def suite() {
  return params.SUITE ?: 'ALL'
}

def reruns() {
  return params.RERUN_FAILED ?: '1'
}

def browser() {
  return params.BROWSER ?: 'chrome'
}

// Selenium Grid from docker/selenium-grid, on the same machine as Jenkins.
def uiArgs() {
  String args = " -Dbrowser=${browser()}"
  return params.GRID ? "${args} -Dgrid.url=http://localhost:4444" : args
}

pipeline {
  agent any

  parameters {
    string(
        name: 'TEST_IDS',
        defaultValue: 'ALL',
        trim: true,
        description: 'ALL runs every test. To run selected tests, enter their IDs separated by '
            + 'commas, e.g. TC-02,TC-04,API-07. IDs are listed in README.md.')
    choice(
        name: 'SUITE',
        choices: ['ALL', 'API', 'UI'],
        description: 'Which test stages run. TEST_IDS still filters the tests inside them.')
    choice(
        name: 'THREADS',
        choices: ['1', '2', '3', '4'],
        description: 'How many tests run at the same time, each in its own browser. '
            + 'On Grid each browser node takes up to 3.')
    choice(
        name: 'RERUN_FAILED',
        choices: ['1', '0', '2'],
        description: 'How many times a failed test runs again. A test that passes on a rerun is '
            + 'reported as flaky, so short outages of the site (HTTP 503, queue full) do not fail '
            + 'the build. 0 turns reruns off.')
    choice(
        name: 'BROWSER',
        choices: ['chrome', 'edge', 'firefox', 'chrome-mobile'],
        description: 'Browser for the UI tests. chrome-mobile: Chrome emulating a phone screen '
            + '(Pixel 7), to check the mobile layout.')
    booleanParam(
        name: 'GRID',
        defaultValue: false,
        description: 'Run the UI tests on Selenium Grid (docker/selenium-grid) instead of a '
            + 'headless browser on the Jenkins machine. Watch them at http://localhost:7900 '
            + '(Chrome), 7901 (Edge) or 7902 (Firefox).')
    booleanParam(
        name: 'REPORT_PORTAL',
        defaultValue: false,
        description: 'Also send results to ReportPortal (http://localhost:8090). '
            + 'Needs the Secret text credential rp-api-key.')
    booleanParam(
        name: 'DASHBOARD',
        defaultValue: false,
        description: 'Also send results to Live Test Dashboard (http://localhost:8095) and add a '
            + 'link to this build. If the server is not running, the build starts it, and it '
            + 'keeps running after the build.')
    string(
        name: 'DASHBOARD_JAR',
        defaultValue: 'C:/Users/ewapa/IdeaProjects/live-test-dashboard/target/live-test-dashboard.jar',
        trim: true,
        description: 'Where the dashboard jar is on the Jenkins machine. Used only with DASHBOARD.')
  }

  options {
    timestamps()
    buildDiscarder(logRotator(numToKeepStr: '20'))
  }

  environment {
    // Config reads TEST_USER_EMAIL / TEST_USER_PASSWORD; Jenkins masks them in the log.
    TEST_USER_EMAIL = credentials('test-user-email')
    TEST_USER_PASSWORD = credentials('test-user-password')
    // Config key "remote": a Jenkins service has no desktop, so a local browser must run
    // headless. Grid browsers ignore it: they have their own screen.
    REMOTE = 'true'
  }

  stages {
    stage('Compile') {
      steps {
        script {
          // Shown next to the build number in the build history.
          String where = params.GRID ? ' on Grid' : ''
          String ids = params.TEST_IDS ?: 'ALL'
          String threads = params.THREADS ?: '1'
          currentBuild.description =
              "${suite()} | ${browser()}${where} | ${threads}x | rerun ${reruns()} | ${ids}"
          startDashboard()
          linkDashboard()
        }
        mvnw('clean test-compile')
      }
    }

    stage('API tests') {
      when {
        expression { suite() in ['ALL', 'API'] }
      }
      steps {
        runTests('com.qa.automation.api.**', 'api')
      }
      post {
        always {
          recordResults('api', 'shop-tests/target/surefire-reports/TEST-com.qa.automation.api.*.xml')
        }
      }
    }

    stage('UI tests') {
      when {
        expression { suite() in ['ALL', 'UI'] }
      }
      steps {
        runTests('com.qa.automation.webui.**', 'ui', uiArgs())
      }
      post {
        always {
          recordResults('ui', 'shop-tests/target/surefire-reports/TEST-com.qa.automation.webui.*.xml')
        }
      }
    }
  }

  post {
    always {
      // One Allure report for both stages: results accumulate in shop-tests/target/allure-results.
      allure results: [[path: 'shop-tests/target/allure-results']]
      archiveArtifacts artifacts: 'shop-tests/target/screenshots/**', allowEmptyArchive: true
      script {
        if (!testIdsFilter()) {
          publishPlots()
        }
      }
    }
  }
}
