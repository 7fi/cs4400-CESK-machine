# CS440: stormy-hyenas


## 1
### Instructions to run the test script
0. Navigate to 1/ and execute: `ls -l runTests.sh`. If it doesn't have execution permissions, 
   run `chmod +x runTests.sh`.
1. Ensure the executable xcount has been made. From 1/ run `make clean && make`.
2. run the script with: `./runTests.sh`
3. For each test, you will see either that it passed, or the difference between its expected 
   output and actual output.

## 2
Idea for test script: can we update it to leverage initially checking /course/cs4400f25/bin/check-program-1 stormy-hyenas
then for week n itll include /course/cs4400f25/bin/check-program-n stormy-hyenas or just hard code as we progress in weeks 2,3,4 etc
