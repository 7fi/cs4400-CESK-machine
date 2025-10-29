((class K$C ()
(method m (x o) (o --> isaD (x))))

(class L$D ()
(method m (x o) (o --> isaC (x))))

(class M$CD ()
    (method isaC (x) (x isa K$C))
    (method isaD (x) (x isa L$D)))

(def c (new K$C()))
(def d (new L$D()))
(def cd (new M$CD()))
(c --> m(d cd)))