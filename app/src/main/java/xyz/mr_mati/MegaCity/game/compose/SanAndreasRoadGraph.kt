package xyz.mr_mati.MegaCity.game.ui.compose

import androidx.compose.ui.geometry.Offset
import java.util.PriorityQueue
import kotlin.math.sqrt

data class RoadNode(
    val id: Int,
    val x: Float,
    val y: Float,
    val connections: List<Int> = emptyList()
)

object SanAndreasRoadGraph {

    // San Andreas Street & Highway Road Graph
    val nodes: List<RoadNode> = listOf(
        // Los Santos Inner City & Streets (0..24)
        RoadNode(0, 1480f, -1700f, listOf(1, 2, 3, 21, 22, 24)),     // LS Ganton / Grove Street
        RoadNode(1, 2100f, -1700f, listOf(0, 4, 5, 20, 21, 23)),     // LS East Los Santos
        RoadNode(2, 1480f, -2200f, listOf(0, 6, 7, 21, 22)),        // LS Idlewood
        RoadNode(3, 1000f, -1700f, listOf(0, 8, 9, 22)),            // LS Market / Downtown
        RoadNode(4, 2700f, -1700f, listOf(1, 10, 20, 23)),          // LS Ocean Docks
        RoadNode(5, 2100f, -1100f, listOf(1, 11, 20, 24)),          // LS Jefferson / Las Colinas
        RoadNode(6, 2100f, -2400f, listOf(2, 10, 12, 21)),          // LS Airport Entrance
        RoadNode(7, 800f, -2200f, listOf(2, 13, 22)),               // LS Santa Maria Beach
        RoadNode(8, 1000f, -1000f, listOf(3, 11, 14)),              // LS Vinewood Hills
        RoadNode(9, 300f, -1700f, listOf(3, 13, 15, 22)),           // LS Marina / Rodeo
        RoadNode(10, 2700f, -2400f, listOf(4, 6, 12)),              // LS Docks Freeway Junction
        RoadNode(11, 1480f, -1000f, listOf(5, 8, 16, 24)),          // LS Temple / Mulholland
        RoadNode(12, 1600f, -2500f, listOf(6, 10)),                 // LSIA Airport Loop
        RoadNode(13, 300f, -2200f, listOf(7, 9, 17)),               // LS Verona Beach
        RoadNode(14, 500f, -500f, listOf(8, 16, 18)),               // Red County Highway South
        RoadNode(15, -300f, -1700f, listOf(9, 17, 19)),             // LS West Coast Highway
        RoadNode(16, 1200f, -300f, listOf(11, 14, 18, 26, 29, 34)), // Red County Crossroads
        RoadNode(17, -800f, -2200f, listOf(13, 15, 25)),            // Flint County Intersection
        RoadNode(18, 1800f, 0f, listOf(14, 16, 26, 30)),            // Blueberry / Montgomery Junction
        RoadNode(19, -1200f, -1500f, listOf(15, 25, 27)),           // Flint County Bridge
        RoadNode(20, 2500f, -1100f, listOf(1, 4, 5, 23)),           // LS Pig Pen / East LS North
        RoadNode(21, 1800f, -2000f, listOf(0, 1, 2, 6)),            // LS Willowfield
        RoadNode(22, 600f, -1700f, listOf(0, 2, 3, 7, 9)),          // LS Commerce
        RoadNode(23, 2700f, -1200f, listOf(1, 4, 20)),              // LS Playa Del Seville
        RoadNode(24, 1800f, -800f, listOf(0, 5, 11)),               // LS Glen Park

        // Red County & Countryside (25..34)
        RoadNode(25, -1200f, -800f, listOf(17, 19, 31)),   // Back o Beyond / San Fierro Highway
        RoadNode(26, 2000f, 600f, listOf(18, 16, 28)),     // Red County North Highway
        RoadNode(27, -2000f, -1500f, listOf(19, 33)),      // Whetstone / Mount Chiliad Base
        RoadNode(28, 2600f, 1000f, listOf(26, 35)),        // LV South Highway Junction
        RoadNode(29, 1200f, 600f, listOf(16, 26, 36)),     // Red County West Highway
        RoadNode(30, 2300f, 0f, listOf(18, 20, 28)),      // Palomino Creek
        RoadNode(31, -1800f, -500f, listOf(25, 37)),       // San Fierro South Entrance
        RoadNode(32, -2500f, -2000f, listOf(27)),          // Angel Pine
        RoadNode(33, -2200f, -1200f, listOf(27, 31)),      // Shady Creeks
        RoadNode(34, 1300f, 200f, listOf(16, 29)),         // Blueberry Acres

        // San Fierro City & Bridges (35..44)
        RoadNode(35, 2600f, 1600f, listOf(28, 38)),        // LV Southeast Freeway
        RoadNode(36, -500f, 500f, listOf(29, 39)),         // San Fierro East Highway
        RoadNode(37, -2400f, -500f, listOf(31, 40)),       // SF Airport Approach
        RoadNode(38, 2000f, 1600f, listOf(35, 41)),        // LV Strip South
        RoadNode(39, -1200f, 500f, listOf(36, 42)),        // SF Easter Basin
        RoadNode(40, -2400f, 200f, listOf(37, 43)),        // SF Downtown
        RoadNode(41, 2000f, 2400f, listOf(38, 44)),        // LV Strip North
        RoadNode(42, -1800f, 1000f, listOf(39, 43)),       // SF Chinatown
        RoadNode(43, -2400f, 1000f, listOf(40, 42, 45)),   // SF Battery Point
        RoadNode(44, 1200f, 2400f, listOf(41, 46)),        // LV West Freeway

        // Las Venturas & Desert / Area 69 (45..50)
        RoadNode(45, -2500f, 1800f, listOf(43, 47)),       // Gant Bridge (SF North)
        RoadNode(46, 1200f, 1600f, listOf(44, 38, 48)),    // LV Airport Junction
        RoadNode(47, -2200f, 2400f, listOf(45, 49)),       // Bayside / Tierra Robada
        RoadNode(48, 0f, 1600f, listOf(46, 49)),           // Fort Carson
        RoadNode(49, -1000f, 2400f, listOf(47, 48, 50)),   // Sherman Dam
        RoadNode(50, 200f, 2400f, listOf(48, 49))          // Verdant Meadows / Area 69
    )

    private fun dist(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x1 - x2
        val dy = y1 - y2
        return sqrt(dx * dx + dy * dy)
    }

    fun findClosestNode(x: Float, y: Float): RoadNode {
        var closest = nodes[0]
        var minD = dist(x, y, closest.x, closest.y)
        for (node in nodes) {
            val d = dist(x, y, node.x, node.y)
            if (d < minD) {
                minD = d
                closest = node
            }
        }
        return closest
    }

    /**
     * Finds the road route thread-safely using Kotlin A* pathfinding.
     */
    fun findRoadRoute(startX: Float, startY: Float, endX: Float, endY: Float): List<Offset> {
        val directDist = dist(startX, startY, endX, endY)

        // If start and destination are in short proximity (< 300m), draw direct road segment
        if (directDist < 300f) {
            return listOf(Offset(startX, startY), Offset(endX, endY))
        }

        val startNode = findClosestNode(startX, startY)
        val endNode = findClosestNode(endX, endY)

        if (startNode.id == endNode.id) {
            return listOf(Offset(startX, startY), Offset(endX, endY))
        }

        val openSet = PriorityQueue<NodeWrapper>(compareBy { it.fScore })
        val gScore = mutableMapOf<Int, Float>()
        val cameFrom = mutableMapOf<Int, Int>()

        nodes.forEach { gScore[it.id] = Float.MAX_VALUE }
        gScore[startNode.id] = 0f

        openSet.add(NodeWrapper(startNode.id, dist(startNode.x, startNode.y, endNode.x, endNode.y)))

        val nodeMap = nodes.associateBy { it.id }

        while (openSet.isNotEmpty()) {
            val currentWrapper = openSet.poll() ?: break
            val currentId = currentWrapper.id

            if (currentId == endNode.id) {
                // Reconstruct Path
                val pathNodes = mutableListOf<RoadNode>()
                var curr: Int? = endNode.id
                while (curr != null) {
                    nodeMap[curr]?.let { pathNodes.add(0, it) }
                    curr = cameFrom[curr]
                }

                val routePoints = mutableListOf<Offset>()
                routePoints.add(Offset(startX, startY))
                pathNodes.forEach { routePoints.add(Offset(it.x, it.y)) }
                routePoints.add(Offset(endX, endY))
                return routePoints
            }

            val currentNode = nodeMap[currentId] ?: continue
            val currentG = gScore[currentId] ?: Float.MAX_VALUE

            for (neighborId in currentNode.connections) {
                val neighborNode = nodeMap[neighborId] ?: continue
                val tentativeG = currentG + dist(currentNode.x, currentNode.y, neighborNode.x, neighborNode.y)

                if (tentativeG < (gScore[neighborId] ?: Float.MAX_VALUE)) {
                    cameFrom[neighborId] = currentId
                    gScore[neighborId] = tentativeG
                    val fScore = tentativeG + dist(neighborNode.x, neighborNode.y, endNode.x, endNode.y)
                    openSet.add(NodeWrapper(neighborId, fScore))
                }
            }
        }

        // Fallback if path not found
        return listOf(Offset(startX, startY), Offset(endX, endY))
    }

    private data class NodeWrapper(val id: Int, val fScore: Float)
}
