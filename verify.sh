#!/bin/sh
# Check the actual binary from this directory or pass another JAR as argument 1.
set -eu
cd "$(dirname "$0")"
jar=${1:-hello-officefloor.jar}
if [ "$#" -eq 0 ] && [ -f target/hello-officefloor.jar ]; then
    jar=target/hello-officefloor.jar
fi
if [ ! -f "$jar" ]; then
    echo "Build the JAR with mvn clean package first." >&2
    exit 1
fi
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
trap 'exit 1' HUP INT TERM
"${CC:-cc}" -std=c11 -O0 -Wall -Wextra -Wpedantic reference/helloworld.c -o "$tmp/original"
"$tmp/original" > "$tmp/reference"
cmp "$tmp/reference" src/test/resources/original.ansi
java -jar "$jar" > "$tmp/actual" 2> "$tmp/normal.err"
cmp "$tmp/reference" "$tmp/actual"
test ! -s "$tmp/normal.err"
java -jar "$jar" --minutes > "$tmp/minuted" 2> "$tmp/minutes"
cmp "$tmp/reference" "$tmp/minuted"
grep -qF "13 permits, 65 ballots" "$tmp/minutes"
grep -qF "0x0bef2f7e" "$tmp/minutes"
echo "The C and Java greetings match byte for byte, with and without minutes."

for office in 6 13; do
    status=0
    java -jar "$jar" --veto="$office" > "$tmp/denied" 2> "$tmp/reason" || status=$?
    test "$status" -eq 1
    test ! -s "$tmp/denied"
    grep -qF "(office $office)" "$tmp/reason"
    echo "Office $office blocked publication. No bytes escaped."
done

status=0
java -jar "$jar" --veto=14 > "$tmp/invalid" 2> "$tmp/usage" || status=$?
test "$status" -eq 2
test ! -s "$tmp/invalid"
grep -qF -- "--veto" "$tmp/usage"
echo "Invalid arguments also produced no greeting."
