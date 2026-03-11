#!/bin/bash

# Test Setup Checklist Script
# This script verifies that the test automation setup is complete

set -e

echo "================================"
echo "Test Automation Setup Checklist"
echo "================================"
echo ""

ERRORS=0
WARNINGS=0

# Color codes
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

check_file() {
    local file=$1
    local description=$2
    
    if [ -f "$file" ]; then
        echo -e "${GREEN}✓${NC} $description"
    else
        echo -e "${RED}✗${NC} $description - NOT FOUND: $file"
        ERRORS=$((ERRORS + 1))
    fi
}

check_directory() {
    local dir=$1
    local description=$2
    
    if [ -d "$dir" ]; then
        echo -e "${GREEN}✓${NC} $description"
    else
        echo -e "${RED}✗${NC} $description - NOT FOUND: $dir"
        ERRORS=$((ERRORS + 1))
    fi
}

echo "📁 Checking Directory Structure..."
check_directory "server/src/test/java/ehacks/_6/server/config" "Test config directory"
check_directory "server/src/test/java/ehacks/_6/server/controller" "Controller test directory"
check_directory "server/src/test/java/ehacks/_6/server/integration" "Integration test directory"
check_directory "server/src/test/java/ehacks/_6/server/e2e" "E2E test directory"
check_directory "server/src/test/resources" "Test resources directory"

echo ""
echo "📄 Checking Base Test Classes..."
check_file "server/src/test/java/ehacks/_6/server/config/BaseIntegrationTest.java" "Base integration test class"
check_file "server/src/test/java/ehacks/_6/server/config/BasePlaywrightTest.java" "Base Playwright test class"
check_file "server/src/test/java/ehacks/_6/server/config/TestUtils.java" "Test utilities class"

echo ""
echo "🧪 Checking Sample Tests..."
check_file "server/src/test/java/ehacks/_6/server/controller/ApiControllerUnitTest.java" "Unit test example"
check_file "server/src/test/java/ehacks/_6/server/integration/ApiIntegrationTest.java" "Integration test example"
check_file "server/src/test/java/ehacks/_6/server/integration/RestApiIntegrationTest.java" "REST API test example"
check_file "server/src/test/java/ehacks/_6/server/integration/RepositoryIntegrationTest.java" "Repository test example"
check_file "server/src/test/java/ehacks/_6/server/e2e/PlaywrightE2ETest.java" "E2E test example"
check_file "server/src/test/java/ehacks/_6/server/config/TestUtilsTest.java" "TestUtils test"

echo ""
echo "⚙️  Checking Configuration Files..."
check_file "server/src/test/resources/application-test.properties" "Test properties"
check_file "server/pom.xml" "Maven POM file"

echo ""
echo "📚 Checking Documentation..."
check_file "server/TEST_AUTOMATION_GUIDE.md" "Test automation guide"
check_file "server/TEST_QUICKSTART.md" "Test quickstart guide"
check_file "server/SETUP_SUMMARY.md" "Setup summary"

echo ""
echo "🔄 Checking CI/CD Configuration..."
check_file ".github/workflows/java-tests.yml" "GitHub Actions workflow"

echo ""
echo "🔍 Checking Maven Wrapper..."
if [ -x "server/mvnw" ]; then
    echo -e "${GREEN}✓${NC} Maven wrapper executable"
else
    if [ -f "server/mvnw" ]; then
        echo -e "${YELLOW}⚠${NC} Maven wrapper exists but not executable"
        echo "   Run: chmod +x server/mvnw"
        WARNINGS=$((WARNINGS + 1))
    else
        echo -e "${RED}✗${NC} Maven wrapper not found"
        ERRORS=$((ERRORS + 1))
    fi
fi

echo ""
echo "🔍 Checking POM Dependencies..."
if grep -q "junit-jupiter" server/pom.xml; then
    echo -e "${GREEN}✓${NC} JUnit 5 dependencies"
else
    echo -e "${RED}✗${NC} JUnit 5 dependencies not found in POM"
    ERRORS=$((ERRORS + 1))
fi

if grep -q "mockito" server/pom.xml; then
    echo -e "${GREEN}✓${NC} Mockito dependency"
else
    echo -e "${RED}✗${NC} Mockito dependency not found in POM"
    ERRORS=$((ERRORS + 1))
fi

if grep -q "playwright" server/pom.xml; then
    echo -e "${GREEN}✓${NC} Playwright dependency"
else
    echo -e "${RED}✗${NC} Playwright dependency not found in POM"
    ERRORS=$((ERRORS + 1))
fi

if grep -q "rest-assured" server/pom.xml; then
    echo -e "${GREEN}✓${NC} RestAssured dependency"
else
    echo -e "${RED}✗${NC} RestAssured dependency not found in POM"
    ERRORS=$((ERRORS + 1))
fi

if grep -q "jacoco" server/pom.xml; then
    echo -e "${GREEN}✓${NC} JaCoCo dependency"
else
    echo -e "${RED}✗${NC} JaCoCo dependency not found in POM"
    ERRORS=$((ERRORS + 1))
fi

echo ""
echo "================================"
echo "Setup Check Results"
echo "================================"

if [ $ERRORS -eq 0 ]; then
    echo -e "${GREEN}✓ All checks passed!${NC}"
    echo ""
    echo "Next steps:"
    echo "1. Run: cd server && chmod +x mvnw"
    echo "2. Run: ./mvnw clean test"
    echo "3. View results in: target/surefire-reports/"
    exit 0
else
    if [ $WARNINGS -gt 0 ]; then
        echo -e "${YELLOW}⚠ $WARNINGS warnings found${NC}"
    fi
    echo -e "${RED}✗ $ERRORS errors found - setup incomplete${NC}"
    echo ""
    echo "Please address the issues above and re-run this script."
    exit 1
fi
