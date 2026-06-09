package machine
import java.util.Scanner

class CoffeeMaker() {
  var water = 400
  var milk = 540
  var beans = 120
  var cups = 9
  var money = 550

  fun takeInput(input: String): Boolean {
    when (input) {
      "buy" -> this.makeCoffee()
      "take" -> this.takeMoney()
      "fill" -> this.fillMachine()
      "remaining" -> this.printState()
      "exit" -> return false
      else -> println("Wrong input")
    }
    return true
  }

  fun printState() {
    println("")
    println("The coffee machine has:")
    println("$water ml of water")
    println("$milk ml of milk")
    println("$beans g of coffee beans")
    println("$cups disposable cups")
    println("$money of money")
    println("")
  }

  fun makeCoffee() {
    println("What do you want to buy? 1 - espresso, 2 - latte, 3 - cappuccino, back - to main menu:")
    when (scanner.nextLine()) {
      "1" -> return makeCup(250, 0, 16, 1, 4)
      "2" -> return makeCup(350, 75, 20, 1, 7)
      "3" -> return makeCup(200, 100, 12, 1, 6)
      "back" -> return
      else -> return println("Wrong input")
    }
  }

  fun takeMoney() {
    println("I gave you \$$money")
    money = 0
  }

  fun fillMachine() {
    println("Write how many ml of water you want to add:")
    val addedWater = scanner.next().toInt()
    println("Write how many ml of milk you want to add:")
    val addedMilk = scanner.next().toInt()
    println("Write how many grams of coffee beans you want to add:")
    val addedCoffee = scanner.next().toInt()
    println("Write how many disposable cups you want to add:")
    val addedCups = scanner.next().toInt()

    water += addedWater
    milk += addedMilk
    beans += addedCoffee
    cups += addedCups
  }

  fun makeCup (waterNeeded: Int, milkNeeded: Int, beansNeeded: Int, cupsNeeded: Int, cost: Int) {
    when {
      water < waterNeeded -> println("Sorry, not enough water!")
      milk < milkNeeded -> println("Sorry, not enough milk!")
      beans < beansNeeded -> println("Sorry, not enough coffee beans!")
      cups < cupsNeeded -> println("Sorry, not enough disposable cups!")
      else -> {
        println("I have enough resources, making you a coffee!")
        water -= waterNeeded
        milk -= milkNeeded
        beans -= beansNeeded
        cups -= cupsNeeded
        money += cost
      }
    }
  }
}

fun main() {
  val scanner = Scanner(System.`in`)
  val coffeeMaker = CoffeeMaker()
  while(true) {
    println("Write action (buy, fill, take, remaining, exit):")
    if (!coffeeMaker.takeInput(scanner.nextLine())) return
  }
}
