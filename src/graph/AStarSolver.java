package src.graph;

import src.structure.ArrayHeapMinPQ;
import edu.princeton.cs.algs4.Stopwatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class AStarSolver<Vertex> implements ShortestPathsSolver<Vertex> {
    /* Store the shortest known distance of a vertex from the source */
    private HashMap<Vertex, Double> distMap;

    /* Store the previous vertex on the shortest known path */
    private HashMap<Vertex, Vertex> edgeMap;

    /* Store vertex with priority = distance-from-the-source + heuristic */
    private ArrayHeapMinPQ<Vertex> vertexPQ;


    private AStarGraph<Vertex> graph; /* Input graph */
    private Vertex goal;
    private double timeLimit;
    private Stopwatch watch;
    private double timeNow = 0.; /* Updated each time an element is removed from PQ */
    private int visited; /* # of elements dequeued */

    public AStarSolver(AStarGraph<Vertex> input, Vertex start, Vertex end, double timeout) {
        /* Initialize private members */
        watch = new Stopwatch();
        graph = input;
        goal = end;
        timeLimit = timeout;
        visited = 0;

        distMap = new HashMap<>();
        distMap.put(start, 0.); /* Source has distance 0. */

        edgeMap = new HashMap<>();
        edgeMap.put(start, null); /* Source's previous vertex is trivial. */

        vertexPQ = new ArrayHeapMinPQ<>();
        vertexPQ.add(start, 0.); /* Source has priority 0. */

        while (vertexPQ.size() > 0 /* PQ non-empty */
                && !reachGoal() /* Goal not to be dequeued yet */
                && checkTime() /* Time limit not exceeded yet */
              ) {
            Vertex vertexCurrent = vertexPQ.removeSmallest();
            visited += 1;
            for (WeightedEdge<Vertex> edge : graph.neighbors(vertexCurrent)) {
                relax(edge);
            }
        }
    }

    private void relax(WeightedEdge<Vertex> edge) {
        Vertex startV = edge.from();
        Vertex endV = edge.to();
        double weight = edge.weight();

        if (updateDistMap(startV, endV, weight)) {
            updateEdgeMap(startV, endV);
            updateVertexPQ(startV, endV);
        }
    }

    /* Update distance of endV if either endV is not in distMap (dist[endV] is infinity)
    *                             or dist[startV] + weight < dist[endV]
    * Return true iff the edge is relaxed (i.e. dist[endV] is updated) */
    private boolean updateDistMap(Vertex startV, Vertex endV, double weight) {
        if (!distMap.containsKey(endV) || distMap.get(startV) + weight < distMap.get(endV)) {
            distMap.put(endV, distMap.get(startV) + weight);
            return true;
        }
        return false;
    }

    /* Update an edge in edgeMap when it is relaxed */
    private void updateEdgeMap(Vertex startV, Vertex endV) {
        edgeMap.put(endV, startV);
    }

    /* Update endV in PQ when the edge it is relaxed (dist[endV] is changed) */
    private void updateVertexPQ(Vertex startV, Vertex endV) {
        double endVHeuristic = graph.estimatedDistanceToGoal(endV, goal);
        if (vertexPQ.contains(endV)) {
            vertexPQ.changePriority(endV, distMap.get(endV) + endVHeuristic);
        } else {
            vertexPQ.add(endV, distMap.get(endV) + endVHeuristic);
        }
    }

    /* Update elapsed time before each execution of removeSmallest from PQ
    *  Return true iff time limit is not exceeded */
    private boolean checkTime() {
        timeNow = watch.elapsedTime();
        return timeNow < timeLimit;
    }

    /* Check whether the goal is reached, i.e. whether the goal is to be removed from PQ.
    *  This function raises error if PQ is empty, but this never occurs in the constructor
    *  because PQ size is always checked beforehand. */
    private boolean reachGoal() {
        return vertexPQ.getSmallest().equals(goal);
    }

    /* The status of outcome, self-explanatory. */
    public SolverOutcome outcome() {
        /* Do NOT use checkTime() instead. We do not want to alter timeNow. */
        if (timeNow >= timeLimit) {
            return SolverOutcome.TIMEOUT;

        /* Do NOT use reachGoal() instead. vertexPQ may be empty. */
        } else if (vertexPQ.size() > 0) {
            return SolverOutcome.SOLVED;
        }

        return SolverOutcome.UNSOLVABLE;
    }

    /* The list of vertices from the source to the goal
    *  Return an empty list if the problem is not solved */
    public List<Vertex> solution() {
        List<Vertex> result = new ArrayList<>();
        if (outcome().equals(SolverOutcome.SOLVED)) {
            Vertex vertexCurrent = goal;
            while (vertexCurrent != null) {
                result.add(vertexCurrent);
                vertexCurrent = edgeMap.get(vertexCurrent);
            }
            Collections.reverse(result);
        }
        return result;
    }

    /* The total weight of solution
    *  Return 0 if the problem is not solved */
    public double solutionWeight() {
        if (outcome().equals(SolverOutcome.SOLVED)) {
            return distMap.get(goal);
        }
        return 0;
    }

    /* # of the vertices being dequeued */
    public int numStatesExplored() {
        return visited;
    }

    /* Time when the program stopped */
    public double explorationTime() {
        return timeNow;
    }
}
