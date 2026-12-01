#!/usr/bin/env bash
# Compiles the project plus the assertion-based tests into a separate test-out/
# directory and runs each suite with assertions enabled. It does not touch src/
# or out/.

set -u

cd "$(dirname "$0")/.." || exit 1

rm -rf test-out
mkdir -p test-out

if ! javac -d test-out $(find src test -name "*.java"); then
  echo "Compilation failed." >&2
  exit 1
fi

status=0
for suite in LinearProbingTest QuadraticProbingTest DoubleHashingTest SeperateChainingTest; do
  echo
  if java -ea -cp test-out "$suite"; then
    :
  else
    status=1
  fi
done

exit "$status"
