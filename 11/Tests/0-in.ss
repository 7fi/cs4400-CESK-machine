((module A (class B ()))
(tmodule X
  (timport A (() ()))
  (class Y ())
  (() ()))

  (timport A (() ()))
  (import X)
  1.0)



expected program?
((class A$B ())
(class X$Y ())
(class A.into.X$B ())
(class A.into.Body$B ())
1.0)

actual output:
((class A.into.Body$A.into.X$A$B())
 (class X$X$Y())
 (class A.into.Body$A.into.X$A$B())
 (class A.into.Body$A.into.X$A$B())
 (class X$X$Y())
 1.0)