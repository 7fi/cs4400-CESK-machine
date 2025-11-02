((module A (class Again () (method getVal () 1.0)))
 (module B (class Again () (method getVal () 2.0)))

(module C (import B) (import A)
(class Actual () (method do ()
    (def again (new Again ()))
    (again --> getVal ()))))

(import C)
(def actual
(new Actual ()))
(actual --> do ()))