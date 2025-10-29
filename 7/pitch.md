# Perma URL
https://github.khoury.northeastern.edu/cs4400-f25/stormy-hyenas/blob/main/7/Test/WrongPitchUnitTests.java

that is a link to the unit test that checks for the correct PITCH implementation. 

This is a integration test that accomplishes the same task:

``` Class
((class C (f)
    (method a (x)
    (this --> f = x)
    (x + x)))

(def x 1.0)
(def two 2.0)
(def c (new C (x)))
(def y (c --> a (two)))
x)
```

We expect this to return 1.0 because x should NOT be shadowed by the tail call.

### Program #1:
```
((class While (count)
(method w ()
     (def d (this --> count))
     (def one -1.0)
     (def e (d + one))
     (if0 e
          (e = e)
        (block (this --> count = e)
                (e = (this --> w ()))))
        e))
(def u 1000.0)
(def w (new While (u)))
(w --> w ()))
```
#### Kontinutation Depth Size 
Start:
1
1
1
1
1
1
1
2
2
2
2
2
2
2
2
2
2
2
2
3
3
3
3
3
4
4
4
4
4
4
4
4
4
4
4
4
5
5
5
5
5
6
6
6
6
6
6
6
6
6
6
6
6
7
7
7
7
7
8
8



### Program #2:
```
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
```

#### Kontinutation Depth Size
Start:
1
1
1
1
1
1
1
1
1
1
2
2
2
2
2
2
2
2
2
2
2
2
3
3
3
3
3
4
3
4
4
4
4
4
4
4
4
4
4
4
4
5
5
5
5
5
6
5
6
6
6
6
6
6
6
6
6
6
6
6
