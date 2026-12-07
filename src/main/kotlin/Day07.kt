import com.microsoft.z3.Context
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status
import utils.AoCDay
import utils.Vec2D
import utils.splitAndMapToInt
import java.math.BigInteger


class Day07 : AoCDay() {

    sealed class Node(val name: String) {
        class AtLocation(name: String, val location: Vec2D) : Node(name)
        class OffsetLocation(name: String, val from: String, val offset: Vec2D) : Node(name)
        class InbetweenLocations(name: String, val a: String, val b: String) : Node(name)
    }

    val recipe = input.map { line ->
        val parts = line.split(" ")
        val name = parts[0]
        when (parts[2]) {
            // <name> is at <x>,<y>
            "at" -> {
                val location = parts[3].splitAndMapToInt(",")
                Node.AtLocation(name, Vec2D(location[0], location[1]))
            }

            // <name> is between <a> and <b>
            "between" -> Node.InbetweenLocations(name, parts[3], parts[5])

            // <name> is <x>,<y> from <other>
            else -> {
                val offset = parts[2].splitAndMapToInt(",")
                Node.OffsetLocation(name, parts[4], Vec2D(offset[0], offset[1]))
            }
        }
    }

    val knownLocations: Map<String, Vec2D> by lazy { solveAll() }

    fun solveAll(): Map<String, Vec2D> = Context().use { ctx ->
        val vars = mutableMapOf<String, Pair<RealExpr, RealExpr>>()
        fun v(name: String) = vars.getOrPut(name) {
            ctx.mkRealConst("${name}_x") to ctx.mkRealConst("${name}_y")
        }

        val solver = ctx.mkSolver()
        for (node in recipe) {
            val (nx, ny) = v(node.name)
            when (node) {
                is Node.AtLocation -> {
                    solver.add(ctx.mkEq(nx, ctx.mkReal(node.location.x)))
                    solver.add(ctx.mkEq(ny, ctx.mkReal(node.location.y)))
                }

                is Node.OffsetLocation -> {
                    val (fx, fy) = v(node.from)
                    solver.add(ctx.mkEq(nx, ctx.mkAdd(fx, ctx.mkReal(node.offset.x))))
                    solver.add(ctx.mkEq(ny, ctx.mkAdd(fy, ctx.mkReal(node.offset.y))))
                }

                // 2 * mid == a + b
                is Node.InbetweenLocations -> {
                    val (ax, ay) = v(node.a)
                    val (bx, by) = v(node.b)
                    solver.add(ctx.mkEq(ctx.mkMul(ctx.mkReal(2), nx), ctx.mkAdd(ax, bx)))
                    solver.add(ctx.mkEq(ctx.mkMul(ctx.mkReal(2), ny), ctx.mkAdd(ay, by)))
                }
            }
        }

        check(solver.check() == Status.SATISFIABLE) { "The rules contradict each other" }
        val model = solver.model
        fun wholeNumber(expr: RealExpr): Int? {
            val value = model.eval(expr, true) as RatNum
            return if (value.bigIntDenominator == BigInteger.ONE) value.bigIntNumerator.toInt() else null
        }

        vars.mapNotNull { (name, xy) ->
            val x = wholeNumber(xy.first) ?: return@mapNotNull null
            val y = wholeNumber(xy.second) ?: return@mapNotNull null
            name to Vec2D(x, y)
        }.toMap()
    }

    override fun part1(): Any {
        return knownLocations["SHOVEL"]!!.toOutputString()
    }

    override fun part2(): Any {
        return knownLocations["X"]!!.toOutputString()
    }

}

fun main() {
    Day07().execute()
}
