# JCompare
Java testing framework built upon JUnit 4 for comparing the behaviour and functionality of objects.

see `test\` for example usages

### Why JCompare?
JCompate (aka the Delta framework) takes two classes of identical signatures and compares their behaviour closely, producing detailed errors for inconsistent behaviour. This package is primarily intended for academic use, wherein students must replicate common CS concepts such as data structures. This package is used for comparing a student's version (the `test` object) to an accepted correct version (the `expected` object), such as the language's native implementation or professor-provided code.