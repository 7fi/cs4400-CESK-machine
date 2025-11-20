((module A (class B ()))
(tmodule X
  (timport A (() ()))
  (class Y ())
  (() ()))

  (timport A (() ()))
  (timport A (() ()))
  (import X)
  1.0)