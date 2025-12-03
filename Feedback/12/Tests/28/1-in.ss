(
    (module a 
        (class A ())
    )
    (tmodule b 
        (timport a (() ((f () Number))))
        (class B ()
            (method f ()
                (def var (new A ()))
                4.0
            )
        )
        (() ((f () Number)))
    )
    (import b)
    (def var (new B ()))
    (var --> f ())
)