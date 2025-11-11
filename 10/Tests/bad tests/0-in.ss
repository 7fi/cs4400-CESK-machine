((tmodule K
  (class C ()
    (method m (x o) (o --> isaD (x))))
    (() ((m (Shape Shape) Number))))

(tmodule L
  (class D ()
    (method m (x o) (o --> isaC (x))))
    (()((m (Shape Shape) Number))))

(tmodule M
    (import K)
    (import L)
    (class CD ()
        (method isaC (x) (x isa C))
        (method isaD (x) (x isa D)))
 (()((isaC (Shape) Number) (isaD (Shape) Number))))

(import K)
(import L)
(import M)

(def c (new C()))
(def d (new D()))
(def cd (new CD()))
(c --> m(d cd)))

Question:
How do we represent methods which takes in objects of an unknown shape