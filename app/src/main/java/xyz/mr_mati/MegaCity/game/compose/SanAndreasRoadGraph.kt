package xyz.mr_mati.MegaCity.game.ui.compose

import android.content.Context
import androidx.compose.ui.geometry.Offset
import org.json.JSONObject
import java.util.PriorityQueue
import kotlin.math.sqrt

data class RoadNode(
    val id: Int,
    val x: Float,
    val y: Float,
    val z: Float = 0f,
    val connections: List<Int> = emptyList()
)

object SanAndreasRoadGraph {

    private val nodes = mutableMapOf<Int, RoadNode>()
    private var isLoaded = false

    private fun dist(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x1 - x2
        val dy = y1 - y2
        return sqrt(dx * dx + dy * dy)
    }

    /**
     * Loads the San Andreas road node network from assets (nodes.json).
     */
    fun load(context: Context) {
        if (isLoaded && nodes.isNotEmpty()) return
        synchronized(this) {
            if (isLoaded && nodes.isNotEmpty()) return
            try {
                val assetManager = context.assets
                val jsonString = try {
                    assetManager.open("nodes.json").bufferedReader().use { it.readText() }
                } catch (e: Exception) {
                    try {
                        assetManager.open("json/nodes.json").bufferedReader().use { it.readText() }
                    } catch (e2: Exception) {
                        null
                    }
                }

                if (!jsonString.isNullOrBlank()) {
                    val root = JSONObject(jsonString)
                    val iterator = root.keys()

                    while (iterator.hasNext()) {
                        val key = iterator.next()
                        val item = root.getJSONObject(key)

                        val links = mutableListOf<Int>()
                        val array = item.optJSONArray("links") ?: item.optJSONArray("connections")

                        if (array != null) {
                            for (i in 0 until array.length()) {
                                links.add(array.getInt(i))
                            }
                        }

                        val id = key.toIntOrNull() ?: continue

                        nodes[id] = RoadNode(
                            id = id,
                            x = item.getDouble("x").toFloat(),
                            y = item.getDouble("y").toFloat(),
                            z = item.optDouble("z", 0.0).toFloat(),
                            connections = links
                        )
                    }
                    isLoaded = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun findClosestNode(x: Float, y: Float): RoadNode? {
        if (nodes.isEmpty()) return null
        return nodes.values.minByOrNull { dist(x, y, it.x, it.y) }
    }

    /**
     * Finds the road route thread-safely using A* pathfinding over San Andreas road nodes.
     */
    fun findRoadRoute(
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        context: Context? = null
    ): List<Offset> {
        context?.let { load(it) }

        val directDist = dist(startX, startY, endX, endY)

        // For short distances (< 200 meters), connect directly
        if (directDist < 200f || nodes.isEmpty()) {
            return listOf(Offset(startX, startY), Offset(endX, endY))
        }

        val start = findClosestNode(startX, startY) ?: return listOf(Offset(startX, startY), Offset(endX, endY))
        val end = findClosestNode(endX, endY) ?: return listOf(Offset(startX, startY), Offset(endX, endY))

        if (start.id == end.id) {
            return listOf(Offset(startX, startY), Offset(endX, endY))
        }

        val openSet = PriorityQueue<NodeWrapper>(compareBy { it.fScore })
        val gScore = mutableMapOf<Int, Float>()
        val cameFrom = mutableMapOf<Int, Int>()
        val closedSet = mutableSetOf<Int>()

        gScore[start.id] = 0f

        openSet.add(
            NodeWrapper(
                id = start.id,
                fScore = dist(start.x, start.y, end.x, end.y),
                gScore = 0f
            )
        )

        while (openSet.isNotEmpty()) {
            val current = openSet.poll() ?: break

            if (current.gScore != gScore[current.id]) continue
            if (current.id in closedSet) continue

            if (current.id == end.id) {
                val path = mutableListOf<RoadNode>()
                var id: Int? = end.id

                while (id != null) {
                    val node = nodes[id] ?: break
                    path.add(0, node)
                    id = cameFrom[id]
                }

                val routePoints = mutableListOf<Offset>()
                routePoints.add(Offset(startX, startY))
                path.forEach {
                    routePoints.add(Offset(it.x, it.y))
                }
                routePoints.add(Offset(endX, endY))
                return routePoints
            }

            closedSet.add(current.id)

            val currentNode = nodes[current.id] ?: continue
            val currentG = gScore[current.id] ?: continue

            for (neighborId in currentNode.connections) {
                if (neighborId in closedSet) continue

                val neighbor = nodes[neighborId] ?: continue
                val tentativeG = currentG + dist(currentNode.x, currentNode.y, neighbor.x, neighbor.y)

                if (tentativeG < (gScore[neighborId] ?: Float.MAX_VALUE)) {
                    cameFrom[neighborId] = current.id
                    gScore[neighborId] = tentativeG

                    val heuristic = dist(neighbor.x, neighbor.y, end.x, end.y)
                    openSet.add(
                        NodeWrapper(
                            id = neighborId,
                            fScore = tentativeG + heuristic,
                            gScore = tentativeG
                        )
                    )
                }
            }
        }

        return listOf(Offset(startX, startY), Offset(endX, endY))
    }

    private data class NodeWrapper(
        val id: Int,
        val fScore: Float,
        val gScore: Float
    )
}
