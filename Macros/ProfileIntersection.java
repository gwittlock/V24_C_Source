import java.util.ArrayList;
import java.util.List;
import Weng.System.*;
import Weng.Access.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import java.lang.Math;

public class ProfileIntersection {

    // Simple Point class
    static class Point {
        double x, y;
        Point(double x, double y) {
            this.x = x;
            this.y = y;
        }
        @Override
        public String toString() {
            return "(" + x + ", " + y + ")";
        }
    }

    // Holds intersection results
    static class IntersectionResult {
        Point intersection;
        Point seg1Start, seg1End;
        Point seg2Start, seg2End;

        IntersectionResult(Point intersection, Point seg1Start, Point seg1End, Point seg2Start, Point seg2End) {
            this.intersection = intersection;
            this.seg1Start = seg1Start;
            this.seg1End = seg1End;
            this.seg2Start = seg2Start;
            this.seg2End = seg2End;
        }

        @Override
        public String toString() {
            return "Intersection at " + intersection +
                   " between segment [" + seg1Start + " -> " + seg1End + "]" +
                   " and segment [" + seg2Start + " -> " + seg2End + "]";
        }
    }

    // Orientation test
    static int orientation(Point p, Point q, Point r) {
        double val = (q.y - p.y) * (r.x - q.x) -
                     (q.x - p.x) * (r.y - q.y);
        if (Math.abs(val) < 1e-9) return 0;
        return (val > 0) ? 1 : 2;
    }

    static boolean onSegment(Point p, Point q, Point r) {
        return q.x <= Math.max(p.x, r.x) + 1e-9 && q.x >= Math.min(p.x, r.x) - 1e-9 &&
               q.y <= Math.max(p.y, r.y) + 1e-9 && q.y >= Math.min(p.y, r.y) - 1e-9;
    }

    static Point getIntersection(Point p1, Point q1, Point p2, Point q2) {
        int o1 = orientation(p1, q1, p2);
        int o2 = orientation(p1, q1, q2);
        int o3 = orientation(p2, q2, p1);
        int o4 = orientation(p2, q2, q1);

        if (o1 != o2 && o3 != o4) {
            return lineLineIntersection(p1, q1, p2, q2);
        }

        if (o1 == 0 && onSegment(p1, p2, q1)) return p2;
        if (o2 == 0 && onSegment(p1, q2, q1)) return q2;
        if (o3 == 0 && onSegment(p2, p1, q2)) return p1;
        if (o4 == 0 && onSegment(p2, q1, q2)) return q1;

        return null;
    }

    static Point lineLineIntersection(Point A, Point B, Point C, Point D) {
        double a1 = B.y - A.y;
        double b1 = A.x - B.x;
        double c1 = a1 * A.x + b1 * A.y;

        double a2 = D.y - C.y;
        double b2 = C.x - D.x;
        double c2 = a2 * C.x + b2 * C.y;

        double det = a1 * b2 - a2 * b1;
        if (Math.abs(det) < 1e-9) return null;

        double x = (b2 * c1 - b1 * c2) / det;
        double y = (a1 * c2 - a2 * c1) / det;
        return new Point(x, y);
    }

    // Check all segments in profile
    static List<IntersectionResult> findProfileIntersections(Point[] profile, boolean closed) {
        List<IntersectionResult> intersections = new ArrayList<>();

        int n = profile.length;
        for (int i = 0; i < n - 1; i++) {
            Point p1 = profile[i];
            Point q1 = profile[i + 1];

            for (int j = i + 2; j < n - 1; j++) {
                if (i == 0 && j == n - 2 && closed) continue;
                Point p2 = profile[j];
                Point q2 = profile[j + 1];

                Point inter = getIntersection(p1, q1, p2, q2);
                if (inter != null) {
                    intersections.add(new IntersectionResult(inter, p1, q1, p2, q2));
                }
            }
        }

        if (closed) {
            Point p1 = profile[n - 1];
            Point q1 = profile[0];
            for (int j = 1; j < n - 2; j++) {
                Point p2 = profile[j];
                Point q2 = profile[j + 1];
                Point inter = getIntersection(p1, q1, p2, q2);
                if (inter != null) {
                    intersections.add(new IntersectionResult(inter, p1, q1, p2, q2));
                }
            }
        }

        return intersections;
    }

    public static void main(String[] args) {
        Point[] profile = {
            new Point(0, 0),
            new Point(5, 5),
            new Point(10, 0),
            new Point(5, -5),
            new Point(0, 0) // closes the loop
        };

        List<IntersectionResult> intersections = findProfileIntersections(profile, true);

        if (intersections.isEmpty()) {
            System.out.println("No intersections found.");
        } else {
            System.out.println("Intersections:");
            for (IntersectionResult r : intersections) {
                System.out.println("  " + r);
            }
        }
    }
}
