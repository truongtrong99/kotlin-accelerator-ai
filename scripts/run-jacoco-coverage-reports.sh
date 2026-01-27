#!/bin/bash
# JaCoCo Coverage Report Script
# Usage: ./scripts/coverage.sh [all|aggregated|module <name>]

set -e
cd "$(dirname "$0")/.."

GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m'

case "${1:-all}" in
    all)
        echo -e "${BLUE}Running per-module + aggregated coverage reports...${NC}"
        ./gradlew clean jacocoReportAll --rerun-tasks
        echo -e "\n${GREEN}Reports generated:${NC}"
        echo "  Aggregated: build/reports/jacoco/all/html/index.html"
        find . -path "*/build/reports/jacoco/jacocoTestReport/html/index.html" -exec echo "  Module: {}" \;
        ;;
    aggregated)
        echo -e "${BLUE}Running aggregated coverage report only...${NC}"
        ./gradlew clean jacocoTestReportAll --rerun-tasks
        echo -e "\n${GREEN}Report: build/reports/jacoco/all/html/index.html${NC}"
        ;;
    module)
        if [ -z "$2" ]; then
            echo "Usage: $0 module <module-name>"
            echo "Examples: $0 module core | $0 module feature:game"
            exit 1
        fi
        echo -e "${BLUE}Running coverage for :$2...${NC}"
        ./gradlew clean ":$2:jacocoTestReport" --rerun-tasks
        echo -e "\n${GREEN}Report: $2/build/reports/jacoco/jacocoTestReport/html/index.html${NC}"
        ;;
    *)
        echo "Usage: $0 [all|aggregated|module <name>]"
        echo "  all        - Per-module + aggregated (default)"
        echo "  aggregated - Aggregated only"
        echo "  module X   - Single module (e.g., core, feature:game)"
        exit 1
        ;;
esac
