package cinema

class Cinema(val rows: Int, val seats: Int) {
  private var room: MutableList<MutableList<Char>> = mutableListOf()
  private var ticketsSold: Int = 0
  private var percentageSold: String = getPercentageSold()
  private var currentIncome: Int = 0
  private var totalIncome: Int = getTotalIncome()

  fun create (): Cinema {
    this.room = IntArray(rows) { i -> i + 1 }.toMutableList().map { CharArray(seats) { 'S' }.toMutableList() }.toMutableList()
    return this
  }

  private fun printMenu() {
    println("1. Show the seats")
    println("2. Buy a ticket")
    println("3. Statistics")
    println("0. Exit")
  }

  private fun getPercentageSold(): String {
    val totalSeats = (rows * seats).toDouble()
    val percentage = (ticketsSold.toDouble() / totalSeats) * 100
    println("tickets sold: $ticketsSold, total seats: $totalSeats, percentage: $percentage")
    return when {
      ticketsSold > 0 -> "%.2f".format(percentage)
      else -> "0.00"
    }
  }

  private fun getTotalIncome(): Int {
    val upToFrontRow = (this.rows / 2)
    val backRows = this.rows - upToFrontRow
    val frontRowTicketSales = upToFrontRow * this.seats * 10
    val backRowTicketSales = backRows * this.seats * 8
    return frontRowTicketSales + backRowTicketSales
  }

  private fun getTicketPrice(rowNumber: Int): Int {
    return when {
      (rows * seats) <= 60 -> 10
      else -> if (rowNumber <= (this.rows / 2)) 10 else 8
    }
  }

  fun showMenu() {
    while(true) {
      printMenu()
      val input = readln()
      when (input) {
        "1" -> showSeats()
        "2" -> buyTicket().showSeats()
        "3" -> showStatistics()
        "0" -> return
        else -> return
      }
    }
  }

  fun buyTicket(): Cinema {
    while(true) {
      // input
      println("Enter a row number:")
      val rowNumber = readln().toInt()
      println("Enter a seat number in that row:")
      val seatNumber = readln().toInt()
      // check if row or seat are out of bounds
      if (rowNumber !in 0..rows || seatNumber !in 0..seats) {
        print("Wrong input!")
        continue
      }
      // check if seat has not already been taken
      if (room[rowNumber-1][seatNumber-1] == 'B') {
        println("That ticket has already been purchased!")
        continue
      }
      // calculate the ticket price
      val ticketPrice = getTicketPrice(rowNumber)
      println("Ticket price: $$ticketPrice")
      // pick the actual seat
      pickSeat(rowNumber, seatNumber)
      break
    }
    return this
  }

  fun pickSeat(rowNumber: Int, seatNumber: Int): Cinema {
    room[rowNumber-1][seatNumber-1] = 'B'
    ++ticketsSold
    percentageSold = getPercentageSold()
    currentIncome += getTicketPrice(rowNumber)
    return this
  }

  fun showSeats() {
    println("Cinema:")
    println("  " + (1..seats).joinToString(" "))
    room.forEachIndexed { index, seats -> println("${index+1} ${seats.joinToString(" ")}") }
  }

  fun showStatistics() {
    println("Number of purchased tickets: $ticketsSold")
    println("Percentage: $percentageSold%")
    println("Current income: $$currentIncome")
    println("Total income: $$totalIncome")
  }
}

fun createCinema(): Cinema {
  println("Enter the number of rows:")
  val rows = readln().toInt()
  println("Enter the number of seats in each row:")
  val seats = readln().toInt()
  return Cinema(rows, seats).create()
}

fun main() {
  createCinema().showMenu()
}
