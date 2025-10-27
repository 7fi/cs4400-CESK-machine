((class While (count)
    (method w(other)
        (def d (this --> count))
        (def one -1.0)
        (def e (d + one))
        (if0 e
            (d = d)
            (block (this --> count = e)
            (e = (other --> w (this)))))
        e))

(class Repeat ()
    (method w(other)
         (other --> w (this))))

(def u 1000.0)
(def r (new Repeat ()))
(def w (new While (u)))
(w --> w(r)))