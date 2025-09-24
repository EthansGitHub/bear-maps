package src.structure;

import src.structure.Point;
import src.structure.PointSet;

import java.util.List;

public class KDTree implements PointSet {
    /* Node in a tree to hold the value, left leg and right leg. */
    private class Node {
        Point value;
        Node left;
        Node right;

        /* Rule of subspace division. -1 if separate by x=const, +1 if by y=const */
        int coordRule;

        Node(int s) {
            coordRule = s;
        }

        void add(Point p, Node n) {
            if (n.value == null) {
                n.value = p;
                return;
            }

            /* Comparison between two points based on x or y coordinates,
            *  dependent on variable coordRule. */
            boolean smaller;
            if (n.coordRule == -1) {
                smaller = (p.getX() <= n.value.getX());
            } else {
                smaller = (p.getY() <= n.value.getY());
            }

            if (smaller) {
                if (n.left == null) {
                    n.left = new Node(-n.coordRule); // Next layer has opposite coordRule.
                }
                add(p, n.left);
            } else {
                if (n.right == null) {
                    n.right = new Node(-n.coordRule); // Next layer has opposite coordRule.
                }
                add(p, n.right);
            }

        }

    }

    private Node tree = new Node(-1); // Convention: root has coordRule=-1.

    public KDTree(List<Point> points) {
        for (Point p : points) {
            tree.add(p, tree);
        }
    }

    @Override
    public Point nearest(double x, double y) {
        Point fix = new Point(x, y); // Define the point of (x, y) for convenience.
        Point best = nearestHelper(fix, tree.value, tree);
        return best;
    }

    /* Recursive functions to check nearest points over a tree. */
    private Point nearestHelper(Point fix, Point best, Node n) {
        if (n == null) {
            return best;
        }

        /* Update the best choice if the value of a node is closer to (x, y) */
        if (Point.distance(n.value, fix) < Point.distance(best, fix)) {
            best = n.value;
        }

        /* coordDiff denotes the difference in x or y coordinates between
        *  (x, y) and the node value. The choice of x or y depends on coordRule. */
        double coordDiff;
        if (n.coordRule == -1) {
            coordDiff = fix.getX() - n.value.getX();
        } else {
            coordDiff = fix.getY() - n.value.getY();
        }

        /* (x, y) must lie on either side (subspace) of a node. The recursive call is
        *  always executed on the subspace containing (x, y). Whether the call is
        *  executed on the other subspace depends on the pruning rule.
        *  Pruning rule: if (x, y) is closer to the temporary nearest point than to
        *  the edge separating two subspaces, then a branch is pruned away. Otherwise,
        *  it is not pruned. */
        if (coordDiff <= 0) {
            best = nearestHelper(fix, best, n.left);
             /* Point.distance gives the L2-norm squared, not just the L2-norm. */
            if (Point.distance(best, fix) > Math.pow(coordDiff, 2)) {
                best = nearestHelper(fix, best, n.right);
            }
        } else {
            best = nearestHelper(fix, best, n.right);
            if (Point.distance(best, fix) > Math.pow(coordDiff, 2)) {
                best = nearestHelper(fix, best, n.left);
            }
        }

        return best;
    }
}
