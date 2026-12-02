#!/usr/bin/env bash
set -euo pipefail

java -jar target/programa-7a-1.0-SNAPSHOT.jar datos/prueba1.csv 386
cp output/output7.txt output/prueba1.txt
java -jar target/programa-7a-1.0-SNAPSHOT.jar datos/prueba2.csv 386
cp output/output7.txt output/prueba2.txt
