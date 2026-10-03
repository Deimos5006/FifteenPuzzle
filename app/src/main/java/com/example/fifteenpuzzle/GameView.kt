package com.example.fifteenpuzzle

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.compareTo
import kotlin.div
import kotlin.rem
import kotlin.text.compareTo

class GameView(context: Context, attrs: AttributeSet?) :
    SurfaceView(context,attrs),
    Runnable {

    private val GRID_SIZE = 4
    private var cellSize = 0f
    private var offsetX = 0f
    private var offsetY = 0f

    // ИГРОВОЕ ПОЛЕ
    private val board = IntArray(GRID_SIZE * GRID_SIZE)

    // Пустая клетка
    private var emptyIndex = 0

    // кисть для рисования
    private val tilePaint = Paint().apply {
        color = Color.parseColor("#3A86FF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    // Кисть для текста на плитках
    private val tileTextPaint = Paint().apply {
        color = Color.WHITE
        textSize = 80f
        isAntiAlias = true
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    //Кисть для пустой клетки
    private val emptyPaint = Paint().apply {
        color = Color.parseColor("#1B263B")
        style = Paint.Style.FILL
    }
    // Кисть для рамки поля
    private val borderPaint = Paint().apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.STROKE
        strokeWidth = 6f
        isAntiAlias = true
    }

    private var thread: Thread? = null
    private var isRunning = false

    init {
        post {
            val topMargin = 200f
            val bottomMargin = 100f

            val availableHeight = height - topMargin - bottomMargin
            val availableWidth = width.toFloat()

            val fieldSize = Math.min(availableWidth, availableHeight)
            cellSize = fieldSize / GRID_SIZE

            offsetX = (width - fieldSize) / 2f
            offsetY = topMargin

            for (i in 0 until GRID_SIZE * GRID_SIZE - 1) {
                board[i] = i + 1
            }
            board[GRID_SIZE * GRID_SIZE - 1] = 0
            emptyIndex = GRID_SIZE * GRID_SIZE -1

            // Перемешиваем
            shuffleBoard()
        }

        holder.addCallback(object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) {
                startGame()
            }

            override fun surfaceChanged(holder: SurfaceHolder, heigt: Int, p2: Int, p3: Int) {}

            override fun surfaceDestroyed(holder: SurfaceHolder) {
                stopGame()
            }
        })
    }

    private fun startGame() {
        if (thread == null) {
            isRunning = true
            thread = Thread(this)
            thread?.start()
        }
    }

    private fun stopGame() {
        isRunning = false
        thread?.join()
        thread = null
    }

    override fun run() {
        while (isRunning) {
            draw()
            try {
                Thread.sleep(16)
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
        }
    }

    private fun draw() {
        val holder = holder ?: return
        val canvas = holder.lockCanvas() ?: return

        //Фон
        canvas.drawColor(Color.parseColor("#0D1B2A"))

        //Плитки
        for (i in 0 until GRID_SIZE * GRID_SIZE) {
            val row = i / GRID_SIZE
            val col = i % GRID_SIZE

            val left = offsetX + col * cellSize
            val top = offsetY + row * cellSize
            val right = left + cellSize
            val bottom = top + cellSize

            if (board[i] == 0 ) {
                // Пустая клетка
                canvas.drawRect(left + 4f, top + 4f, right - 4f, bottom - 4f, emptyPaint)
            } else {
                //Плитка с числом
                canvas.drawRoundRect(
                    left + 4f, top + 4f, right - 4f, bottom - 4f,
                    15f, 15f, tilePaint
                )
                // Число по центру
                val textX = left + cellSize / 2
                val textY = top + cellSize / 2 - (tileTextPaint.descent() + tileTextPaint.ascent()) / 2
                canvas.drawText(board[i].toString(), textX, textY, tilePaint)
            }
        }
        // Рамка поля
        val fieldRight = offsetX + GRID_SIZE * cellSize
        val fieldBottom = offsetY + GRID_SIZE * cellSize
        canvas.drawRect(offsetX, offsetY, fieldRight, fieldBottom, borderPaint)

        holder.unlockCanvasAndPost(canvas)
    }
    private fun shuffleBoard() {
        repeat(1000) {
            // Находим возможные ходы
            val moves = mutableListOf<Int>()
            val row = emptyIndex / GRID_SIZE
            val col = emptyIndex % GRID_SIZE

            if (row > 0) moves.add(emptyIndex - GRID_SIZE)
            if (row < GRID_SIZE - 1) moves.add(emptyIndex + GRID_SIZE)
            if (col > 0) moves.add(emptyIndex - 1)
            if (col < GRID_SIZE - 1) moves.add(emptyIndex + 1)

            // Случайный ход
            val move = moves.random()
            swapTiles(emptyIndex, move)
            emptyIndex = move
        }
    }

    private fun swapTiles(a: Int, b: Int) {
        val temp = board[a]
        board[a] = board[b]
        board[b] = temp
    }
}
