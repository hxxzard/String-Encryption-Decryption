#!/bin/bash
# Запуск всех тестов: сравнивает вывод программы с outputN.txt
pass=0; fail=0
for in in tests/input*.txt; do
  n=${in#tests/input}; n=${n%.txt}
  actual=$(java src/Main.java "$in")
  expected=$(cat "tests/output$n.txt")
  if [ "$actual" == "$expected" ]; then echo "Test $n: PASS"; pass=$((pass+1))
  else echo "Test $n: FAIL (got: '$actual', expected: '$expected')"; fail=$((fail+1)); fi
done
echo "Passed: $pass, Failed: $fail"
