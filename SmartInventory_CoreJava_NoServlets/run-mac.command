#!/bin/bash
cd "$(dirname "$0")"
mvn clean package || exit 1
java -jar target/smart-inventory-jar-with-dependencies.jar
