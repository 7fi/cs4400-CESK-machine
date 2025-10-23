### Program #1:


(class While (count)
(method w()
     (def d (this --> count))
     (def one -1.0)
     (def e (d + one))
     (if0 e
          (e = e)
        (block (this --> count = e)
                (this --> w ()))))
(def u 1000.0)
(def w (new While (u)))
(w --> w ()))

### Program #2:

((class While (count)
    (method w(other)
        (def d (this --> count))
        (if0 d
            (d = d)
            (block (this --> count = (d - 1.0))
                    (other --> w (this))))))
(class Repeat ()
    (method w(other)
         (other --> w (this))))
(def r (new Repeat ()))
(def w (new While ()))
(w --> w(r)))