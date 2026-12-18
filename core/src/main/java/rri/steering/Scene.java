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
            shapes.setColor(0.55f, 0.78f, 0.42f, 1f);
            shapes.circle(point.x, point.y, 5f);
        }
        for (int i = 0; i < markers.size; i++) {
            PointLocation marker = markers.get(i);
            shapes.setColor(marker.color);
            shapes.circle(marker.position.x, marker.position.y, 5f);
        }
        for (int i = 0; i < agents.size; i++) {
            SteeringAgent agent = agents.get(i);
            if (agent.marker == SteeringAgent.Marker.TRIANGLE) drawTriangle(shapes, agent);
        }
        for (int i = 0; i < agents.size; i++) {
            SteeringAgent agent = agents.get(i);
            if (agent.marker == SteeringAgent.Marker.TARGET) {
                shapes.setColor(agent.color);
                shapes.circle(agent.position.x, agent.position.y, 11f);
            }
        }
        if (wander != null && wander.getInternalTargetPosition() != null) {
            Vector2 target = wander.getInternalTargetPosition();
            shapes.setColor(0.95f, 0.35f, 0.3f, 1f);
            shapes.circle(target.x, target.y, 4f);
        }
        if (follow != null && follow.getInternalTargetPosition() != null) {
            Vector2 target = follow.getInternalTargetPosition();
            shapes.setColor(0.98f, 0.85f, 0.25f, 1f);
            shapes.circle(target.x, target.y, 5f);
        }
    }

    public void drawLines(ShapeRenderer shapes) {
        shapes.setColor(0.55f, 0.58f, 0.62f, 1f);
        shapes.rect(1.5f, 1.5f, Math.max(0f, width - 3f), Math.max(0f, height - 3f));

        if (path.size >= 2) {
            shapes.setColor(0.55f, 0.78f, 0.42f, 1f);
            for (int i = 0; i < path.size - 1; i++) {
                Vector2 a = path.get(i);
                Vector2 b = path.get(i + 1);
                shapes.line(a.x, a.y, b.x, b.y);
            }
            if (closedPath) {
                Vector2 a = path.get(path.size - 1);
                Vector2 b = path.get(0);
                shapes.line(a.x, a.y, b.x, b.y);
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
            shapes.setColor(0.85f, 0.75f, 0.4f, 1f);
            if (type == BehaviorType.INTERPOSE && first != null && second != null) {
                shapes.line(first.position.x, first.position.y, second.position.x, second.position.y);
            } else if (type == BehaviorType.FACE && triangle != null && first != null) {
                shapes.line(triangle.position.x, triangle.position.y, first.position.x, first.position.y);
            }
        }

        if (wander != null && wander.getWanderCenter() != null) {
            Vector2 center = wander.getWanderCenter();
            shapes.setColor(0.35f, 0.85f, 0.45f, 1f);
            shapes.circle(center.x, center.y, wander.getWanderRadius());
        }

        for (int i = 0; i < agents.size; i++) {
            SteeringAgent agent = agents.get(i);
            if (agent.drawRadius) {
                shapes.setColor(agent.color.r, agent.color.g, agent.color.b, 0.45f);
                shapes.circle(agent.position.x, agent.position.y, agent.boundingRadius);
            }
            if (agent.marker == SteeringAgent.Marker.TARGET) {
                shapes.setColor(0.15f, 0.1f, 0.08f, 1f);
                shapes.line(agent.position.x - 14f, agent.position.y, agent.position.x + 14f, agent.position.y);
                shapes.line(agent.position.x, agent.position.y - 14f, agent.position.x, agent.position.y + 14f);
            } else if (agent.independentFacing && agent.linearVelocity.len2() > 100f) {
                float scale = 0.18f;
                shapes.setColor(0.98f, 0.85f, 0.25f, 1f);
                shapes.line(agent.position.x, agent.position.y,
                        agent.position.x + agent.linearVelocity.x * scale,
                        agent.position.y + agent.linearVelocity.y * scale);
            }
        }
    }

    private static void drawTriangle(ShapeRenderer shapes, SteeringAgent agent) {
        float length = Math.max(13f, agent.boundingRadius + 2f);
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
