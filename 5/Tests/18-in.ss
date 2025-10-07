((def x = 1.0)
    (block (def y 3.0) (def x 2.0) (x = (x + y)))
    x)



// store : 0 --> 1.0  (x)
// e2:  x --> 0
// e1 : x --> 0

// <(def x 1), e1>
// <(block (def y 3.0) (def x 2.0) (x = (x + y))), e2>