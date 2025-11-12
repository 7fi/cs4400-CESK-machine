(module N (class B ()
                (method m (o)
                (def x 1.0)
                (x + o))))

((tmodule M (timport N (() ((m (Number) Number))))
            (class A ()
                (method m (o)
                    (def x 1.0)
                    (o --> m (x))))
    (() ((m ((() ((m (Number) Number)))) Number))))


(import M)
(timport N (() ((m (Number) Number))))
(def x (new A ()))
(def y (new B ()))
(x --> m (y)))