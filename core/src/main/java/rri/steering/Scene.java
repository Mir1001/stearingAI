package rri.steering;

import com.badlogic.gdx.ai.steer.behaviors.FollowPath;
import com.badlogic.gdx.ai.steer.behaviors.Wander;
import com.badlogic.gdx.ai.steer.utils.paths.LinePath;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/** Trenutno izbrano vedenje: agenti, pot in pomožne točke. */
public class Scene {
    public float width;
    public float height;
    public BehaviorType type;
    public boolean trackMouse;
    public boolean closedPath;
    public SteeringAgent mouseTarget;
    public Wander<Vector2> wander;
    public FollowPath<Vector2, LinePath.LinePathParam> follow;
    /** 1 je prvotna hitrost. Privzeto je 20 % počasneje. */
    public float timeScale = 0.8f;

    private static final float STROKE = 4f;

    public final Array<SteeringAgent> agents = new Array<>();
    public final Array<Vector2> path = new Array<>();
    public final Array<PointLocation> markers = new Array<>();

    public void reset(float width, float height, BehaviorType type) {
        this.width = width;
        this.height = height;
        this.type = type;
        trackMouse = false;
        closedPath = false;
        mouseTarget = null;
        wander = null;
        follow = null;
        agents.clear();
        path.clear();
        markers.clear();
    }

    public SteeringAgent nearestDraggable(Vector2 point, float maxDistance) {
        SteeringAgent best = null;
        float bestDistance = maxDistance;
        for (int i = 0; i < agents.size; i++) {
            SteeringAgent agent = agents.get(i);
            if (!agent.draggable) continue;
            float distance = agent.position.dst(point);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = agent;
            }
        }
        return best;
    }

    public void update(float delta) {
        for (int i = 0; i < agents.size; i++) {
            agents.get(i).update(delta, width, height);
        }
    }

    public void drawFilled(ShapeRenderer shapes) {
        for (int i = 0; i < path.size; i++) {
            Vector2 point = path.get(i);
            shapes.setColor(0.1f, 0.62f, 0.16f, 1f);
            shapes.circle(point.x, point.y, 7f);
        }
        for (int i = 0; i < markers.size; i++) {
            PointLocation marker = markers.get(i);
            shapes.setColor(marker.color);
            shapes.circle(marker.position.x, marker.position.y, 7f);
        }
        for (int i = 0; i < agents.size; i++) {
            SteeringAgent agent = agents.get(i);
            if (agent.marker == SteeringAgent.Marker.TRIANGLE) drawTriangle(shapes, agent);
        }
        for (int i = 0; i < agents.size; i++) {
            SteeringAgent agent = agents.get(i);
            if (agent.marker == SteeringAgent.Marker.TARGET) {
                shapes.setColor(agent.color);
                shapes.circle(agent.position.x, agent.position.y, 15f);
            }
        }
        if (wander != null && wander.getInternalTargetPosition() != null) {
            Vector2 target = wander.getInternalTargetPosition();
            shapes.setColor(0.9f, 0.1f, 0.08f, 1f);
            shapes.circle(target.x, target.y, 6f);
        }
        if (follow != null && follow.getInternalTargetPosition() != null) {
            Vector2 target = follow.getInternalTargetPosition();
            shapes.setColor(0.92f, 0.58f, 0.02f, 1f);
            shapes.circle(target.x, target.y, 7f);
        }
    }

    public void drawStrokes(ShapeRenderer shapes) {
        shapes.setColor(0.45f, 0.48f, 0.52f, 1f);
        strokeRect(shapes, 1.5f, 1.5f, Math.max(0f, width - 3f), Math.max(0f, height - 3f));

        if (path.size >= 2) {
            shapes.setColor(0.1f, 0.62f, 0.16f, 1f);
            for (int i = 0; i < path.size - 1; i++) {
                Vector2 a = path.get(i);
                Vector2 b = path.get(i + 1);
                shapes.rectLine(a.x, a.y, b.x, b.y, STROKE);
            }
            if (closedPath) {
                Vector2 a = path.get(path.size - 1);
                Vector2 b = path.get(0);
                shapes.rectLine(a.x, a.y, b.x, b.y, STROKE);
            }
        }

        if (type == BehaviorType.INTERPOSE || type == BehaviorType.FACE) {
            SteeringAgent first = null;
            SteeringAgent second = null;
            SteeringAgent triangle = null;
            for (int i = 0; i < agents.size; i++) {
                SteeringAgent agent = agents.get(i);
                if (agent.marker == SteeringAgent.Marker.TARGET) {
                    if (first == null) first = agent;
                    else if (second == null) second = agent;
                } else if (triangle == null) {
                    triangle = agent;
                }
            }
            shapes.setColor(0.78f, 0.42f, 0.02f, 1f);
            if (type == BehaviorType.INTERPOSE && first != null && second != null) {
                shapes.rectLine(first.position.x, first.position.y, second.position.x, second.position.y, STROKE);
            } else if (type == BehaviorType.FACE && triangle != null && first != null) {
                shapes.rectLine(triangle.position.x, triangle.position.y, first.position.x, first.position.y, STROKE);
            }
        }

        if (wander != null && wander.getWanderCenter() != null) {
            Vector2 center = wander.getWanderCenter();
            shapes.setColor(0.05f, 0.62f, 0.18f, 1f);
            ring(shapes, center.x, center.y, wander.getWanderRadius());
        }

        for (int i = 0; i < agents.size; i++) {
            SteeringAgent agent = agents.get(i);
            if (agent.drawRadius) {
                shapes.setColor(agent.color.r, agent.color.g, agent.color.b, 0.85f);
                ring(shapes, agent.position.x, agent.position.y, agent.boundingRadius);
            }
            if (agent.marker == SteeringAgent.Marker.TARGET) {
                shapes.setColor(0.12f, 0.08f, 0.06f, 1f);
                shapes.rectLine(agent.position.x - 18f, agent.position.y, agent.position.x + 18f, agent.position.y, STROKE);
                shapes.rectLine(agent.position.x, agent.position.y - 18f, agent.position.x, agent.position.y + 18f, STROKE);
            } else if (agent.independentFacing && agent.linearVelocity.len2() > 100f) {
                float scale = 0.18f;
                shapes.setColor(0.9f, 0.52f, 0.02f, 1f);
                shapes.rectLine(agent.position.x, agent.position.y,
                        agent.position.x + agent.linearVelocity.x * scale,
                        agent.position.y + agent.linearVelocity.y * scale, STROKE);
            }
        }
    }

    private static void strokeRect(ShapeRenderer shapes, float x, float y, float width, float height) {
        shapes.rectLine(x, y, x + width, y, STROKE);
        shapes.rectLine(x + width, y, x + width, y + height, STROKE);
        shapes.rectLine(x + width, y + height, x, y + height, STROKE);
        shapes.rectLine(x, y + height, x, y, STROKE);
    }

    private static void ring(ShapeRenderer shapes, float x, float y, float radius) {
        int segments = 28;
        float step = MathUtils.PI2 / segments;
        float previousX = x + radius;
        float previousY = y;
        for (int i = 1; i <= segments; i++) {
            float angle = i * step;
            float nextX = x + MathUtils.cos(angle) * radius;
            float nextY = y + MathUtils.sin(angle) * radius;
            shapes.rectLine(previousX, previousY, nextX, nextY, STROKE);
            previousX = nextX;
            previousY = nextY;
        }
    }

    private static void drawTriangle(ShapeRenderer shapes, SteeringAgent agent) {
        float length = Math.max(18f, agent.boundingRadius + 4f);
        float half = length * 0.5f;
        float back = length * 0.65f;
        float cos = MathUtils.cos(agent.orientation);
        float sin = MathUtils.sin(agent.orientation);
        float x = agent.position.x;
        float y = agent.position.y;
        float noseX = x + cos * length;
        float noseY = y + sin * length;
        float leftX = x - cos * back - sin * half;
        float leftY = y - sin * back + cos * half;
        float rightX = x - cos * back + sin * half;
        float rightY = y - sin * back - cos * half;
        shapes.setColor(agent.color);
        shapes.triangle(noseX, noseY, leftX, leftY, rightX, rightY);
    }
}
