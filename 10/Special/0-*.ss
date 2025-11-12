(
  (module CoffeeShop
    (class CoffeeMachine ()
      (method brew ()
        (new CoffeeMachine ())))
    )

  (tmodule Staff
    (timport CoffeeShop (() ((brew () Number)) ))
    (class Barista ()
      (method makeCoffee ()
        (def m (new CoffeeMachine ()))
        (m --> brew ())
        35.0))
    ( () ((makeCoffee () Number)) ))

  (timport CoffeeShop ( () ((brew () Number)) ))
  (import Staff)
  (def alex (new Barista ()))
  (alex --> makeCoffee ())
)
