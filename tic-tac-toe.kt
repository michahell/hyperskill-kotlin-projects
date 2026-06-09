package tictactoe

import kotlin.math.abs

class GameBoard(initialBoard: String = "_________") {

  val emptyCharacter: Char = '_'
  var turn: Int = 1

  fun makeBoard(serialisedBoard: String): MutableList<MutableList<Char>> {
    return mutableListOf(
      serialisedBoard.substring(0..2).toMutableList(),
      serialisedBoard.substring(3..5).toMutableList(),
      serialisedBoard.substring(6..8).toMutableList(),
    )
  }

  val state: MutableList<MutableList<Char>> = this.makeBoard(initialBoard)

  override fun toString(): String {
    return this.printBoard(this.state)
  }

  fun getBoardState(): Pair<String, Int> {
    return when {
      // check if IMPOSSIBLE: board is not in impossible state first
      this.isImpossibleMove() -> Pair("Impossible", turn)
      // check if X WINS: player X has won
      this.hasWinsFor('X') -> Pair("X wins", turn)
      // check if O WINS: player O has won
      this.hasWinsFor('O') -> Pair("O wins", turn)
      // check if DRAW (neither player has won, all places has a player Char)
      this.isDraw() -> Pair("Draw", turn)
      // check if GAME NOT FINISHED (neither player has won because there are missing places)
      else -> Pair("Game not finished", turn)
    }
  }

  fun isEmptyAt(coords: Pair<Int, Int>): Boolean {
    val stateCoords = coordsToGameStateCoords(coords.first, coords.second)
    return state[stateCoords.first][stateCoords.second] == emptyCharacter
  }

  fun update(player: Char, coords: Pair<Int, Int>?) {
    if (coords == null) {
      return
    }
    val stateCoords = coordsToGameStateCoords(coords.first, coords.second)
    val row = state[stateCoords.first]
    row[stateCoords.second] = player
    state[stateCoords.first] = row
    turn = ++turn
  }

  private fun coordsToGameStateCoords(first: Int, second: Int): Pair<Int, Int> {
    return Pair(first - 1, second - 1)
  }

  private fun printBoard(board: List<List<Char>>): String {
    return "---------\n${board.map { "| ${it.joinToString(" ")} |" }.joinToString("\n")}\n---------"
  }

  private fun isImpossibleMove(): Boolean {
    val xWon = this.hasWinsFor('X')
    val oWon = this.hasWinsFor('O')
    val xPlayerSymbols = this.calcSymbolsFor('X')
    val oPlayerSymbols = this.calcSymbolsFor('O')
    val difference = abs(xPlayerSymbols - oPlayerSymbols)
    val tooLargeDifference = (difference >= 2)

//    println("xWon? $xWon, oWon? $oWon");
//    println("xPlayer symbols: $xPlayerSymbols, oPlayerSymbols: $oPlayerSymbols. difference between players: $difference");

    return when {
      // impossible is when either both X won and O won:
      xWon && oWon -> true
      // OR when the difference between X'es and O's is more than 2:
      tooLargeDifference -> true
      // otherwise the board state is at least valid!
      else -> false
    }
  }

  private fun calcSymbolsFor(player: Char): Int {
    val count: Int = this.state.map<List<Char>, Int> { it.count { it.compareTo(player) == 0 } }.sum()
//    println("player $player count: $count")
    return count
  }

  private fun hasWinsFor(player: Char): Boolean {
    val horizontalWin: Boolean = this.hasHorizontalWin(player)
    val verticalWin: Boolean = this.hasVerticalWin(player)
    val diagonalWin: Boolean = this.hasDiagonalWin(player)
    return horizontalWin || verticalWin || diagonalWin
  }

  private fun hasHorizontalWin(player: Char): Boolean {
    return this.checkHorizontals(player, this.state)
  }

  private fun hasVerticalWin(player: Char): Boolean {
    // first rotate board left...
    val rotatedBoard = this.getRotatedBoardLeft()
    // so we can check horizontals only!
    return this.checkHorizontals(player, rotatedBoard)
  }

  private fun hasDiagonalWin(player: Char): Boolean {
    // check top left to bottom right diagonal
    val topLeftToBottomRightDiagonal: Boolean = (
      this.state[0][0] == player &&
        this.state[1][1] == player &&
        this.state[2][2] == player
      )
    // check top right to bottom left diagonal
    val topRightToBottomLeftDiagonal: Boolean = (
      this.state[2][0] == player &&
        this.state[1][1] == player &&
        this.state[0][2] == player
      )
    return topLeftToBottomRightDiagonal || topRightToBottomLeftDiagonal
  }

  private fun isDraw(): Boolean {
    val emptySpaces: Int = this.state.map<List<Char>, Int> { it.count { it.compareTo('_') == 0 } }.sum()
    return emptySpaces == 0
  }

  private fun checkHorizontals(player: Char, board: List<List<Char>>): Boolean {
    return board.any { it -> it.all { it == player } }
  }

  private fun getRotatedBoardLeft(): MutableList<MutableList<Char>> {
    // rotate 2D matrix 90 degrees
    val rotatedBoard: MutableList<MutableList<Char>> = this.state.toMutableList().map { it.toMutableList() }.toMutableList()

    val maxIndex = this.state.size - 1
    for ((rowIndex, row) in this.state.withIndex()) {
      for (columnIndex in row.indices) {
        rotatedBoard[rowIndex][columnIndex] = this.state[columnIndex][maxIndex-rowIndex]
        // SO

        // 1,2,3
        // 4,5,6
        // 7,8,9

        // needs to become:

        // 3,6,9
        // 2,5,8
        // 1,4,7

        // manual tracing:

        // R 0,0 = S 0,2
        // R 0,1 = S 1,2
        // R 0,2 = S 2,2

        // R 1,0 = S 0,1
        // R 1,1 = S 1,1
        // R 1,2 = S 2,1
      }
    }
    return rotatedBoard
  }
}

fun processPlayerInput(board: GameBoard, player: Char) {
  var validFutureBoardState = false
  var coords: Pair<Int, Int>? = null

  //  Keep prompting the user to enter the coordinates until the user input is valid.
  while (!validFutureBoardState) {
    try {
      val input = readln().split(" ")
      if (input.any { it.toInt() !in 1..3 }) {
        println("Coordinates should be from 1 to 3!")
        continue;
      }
      coords = Pair(input.first().toInt(), input.last().toInt())
      if (board.isEmptyAt(coords)) {
        validFutureBoardState = true
      } else {
        println("This cell is occupied! Choose another one!")
      }
    } catch (e: NumberFormatException) {
      println("You should enter numbers!")
    } catch (e: Exception) {
      println(e)
    }
  }
  // perform valid future board state
  board.update(player, coords)
}

fun startGameLoop(board: GameBoard) {
  var endState: String
  do {
    val turn = board.getBoardState().second
    val player = if (turn % 2 == 0) 'X' else 'O'
//    println("Player $player's turn: $turn")
    processPlayerInput(board, player)
    println(board)
    endState = board.getBoardState().first
  } while (endState == "Game not finished")

  // game is finished
  println(endState)
}

fun main() {
  val board = GameBoard()
  println(board)
  startGameLoop(board)
}
