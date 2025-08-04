package com.example.gatowear.presentation

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import com.example.gatowear.databinding.ActivityMainBinding

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding
    private var board = Array(3) { Array(3) { "" } }
    private var playerXTurn = true
    private var gameOver = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initGameBoard()        // Configura los listeners de los botones
        updatePlayerTurnText()

        binding.resetButton.setOnClickListener {
            resetGame()
        }
    }

    private fun initGameBoard() {
        // Asignar click listener a cada botón del grid
        for (i in 0 until binding.gameBoard.childCount) {
            val button = binding.gameBoard.getChildAt(i) as Button
            // IMPORTANTE: usar lambda con parámetro para que funcione correctamente
            button.setOnClickListener {
                onCellClick(button)
            }
        }
    }

    private fun onCellClick(button: Button) {
        if (gameOver) return

        val tag = button.tag?.toString() ?: return
        if (tag.length != 2) return // valida que el tag sea válido

        val row = tag[0].digitToInt()
        val col = tag[1].digitToInt()

        if (board[row][col].isNotEmpty()) return // Ya está ocupado

        val currentPlayer = if (playerXTurn) "X" else "O"
        button.text = currentPlayer
        board[row][col] = currentPlayer

        if (checkForWin()) {
            binding.playerTurnTextView.text = "$currentPlayer ¡Ganó!"
            gameOver = true
        } else if (isBoardFull()) {
            binding.playerTurnTextView.text = "¡Empate!"
            gameOver = true
        } else {
            playerXTurn = !playerXTurn
            updatePlayerTurnText()
        }
    }

    private fun updatePlayerTurnText() {
        binding.playerTurnTextView.text = if (playerXTurn) "Turno de X" else "Turno de O"
    }

    private fun resetGame() {
        board = Array(3) { Array(3) { "" } }
        gameOver = false
        playerXTurn = true

        for (i in 0 until binding.gameBoard.childCount) {
            val button = binding.gameBoard.getChildAt(i) as Button
            button.text = ""
        }
        updatePlayerTurnText()
    }

    private fun checkForWin(): Boolean {
        val lines = arrayOf(
            arrayOf(board[0][0], board[0][1], board[0][2]),
            arrayOf(board[1][0], board[1][1], board[1][2]),
            arrayOf(board[2][0], board[2][1], board[2][2]),
            arrayOf(board[0][0], board[1][0], board[2][0]),
            arrayOf(board[0][1], board[1][1], board[2][1]),
            arrayOf(board[0][2], board[1][2], board[2][2]),
            arrayOf(board[0][0], board[1][1], board[2][2]),
            arrayOf(board[0][2], board[1][1], board[2][0])
        )
        return lines.any { it[0].isNotEmpty() && it[0] == it[1] && it[1] == it[2] }
    }

    private fun isBoardFull(): Boolean {
        return board.all { row -> row.all { it.isNotEmpty() } }
    }
}
