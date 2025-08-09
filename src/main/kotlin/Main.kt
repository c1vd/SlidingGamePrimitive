import org.openrndr.application
import org.openrndr.color.ColorRGBa
import org.openrndr.draw.loadFont
import org.openrndr.extra.color.presets.LIGHT_YELLOW
import org.openrndr.math.IntVector2


fun IntVector2(x: Double, y: Double): IntVector2 {
    return IntVector2(x.toInt(), y.toInt())
}

fun main() {
    val size = 4
    application {
        configure {
            width = 350
            height = width
            title = "15"
        }
        program {
            val font = loadFont("data/fonts/default.otf", 48.0)
            var field = (0 until size * size).shuffled().toMutableList()

            field = mutableListOf(
                1, 2, 3, 4,
                5, 6, 7, 8,
                9, 10, 15, 11,
                13, 14, 0, 12
            )
            var s = -5.0
            mouse.buttonDown.listen {
                val mousePos = IntVector2(it.position.x / width * size, it.position.y / height * size)

                if (mousePos.x in 0..size - 1 && mousePos.y in 0..size - 1) {
                    val nilIndex = field.indexOf(0)
                    val nilPos = IntVector2(nilIndex % size, nilIndex / size)

                    if (nilPos == mousePos) return@listen

                    if ((mousePos - nilPos).length < 1.2) {
                        field[mousePos.x + mousePos.y * size] = field[nilPos.x + nilPos.y * size].also {
                            field[nilPos.x + nilPos.y * size] = field[mousePos.x + mousePos.y * size]
                        }
                    }
                }
                if (field == (1 until size * size).toMutableList() + mutableListOf(0)) {
                    field = (0 until size * size).shuffled().toMutableList()
                    s = seconds
                }
            }

            extend {
                drawer.clear(ColorRGBa.LIGHT_YELLOW)
                drawer.fontMap = font
                drawer.fill = ColorRGBa.BLACK
                if (seconds - s > 1.0) {
                    for (i in 1..size - 1) {
                        drawer.lineSegment(
                            i * width / size.toDouble(),
                            0.0,
                            i * width / size.toDouble(),
                            height.toDouble()
                        )
                        drawer.lineSegment(
                            0.0,
                            i * height / size.toDouble(),
                            width.toDouble(),
                            i * height / size.toDouble()
                        )
                    }
                    for (x in 0..size - 1) {
                        for (y in 0..size - 1) {
                            when (val fieldValue = field[y * size + x]) {
                                0 -> null
                                else -> drawer.text(
                                    fieldValue.toString(),
                                    x * width / size.toDouble() + 20,
                                    y * height / size.toDouble() + 50
                                )
                            }
                        }
                    }
                } else {
                    drawer.text("Ты это сделал!", 20.0, 150.0)
                }

            }
        }
    }
}