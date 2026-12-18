package rri.steering;

import com.badlogic.gdx.ai.steer.behaviors.Alignment;
import com.badlogic.gdx.ai.steer.behaviors.Arrive;
import com.badlogic.gdx.ai.steer.behaviors.BlendedSteering;
import com.badlogic.gdx.ai.steer.behaviors.Cohesion;
import com.badlogic.gdx.ai.steer.behaviors.CollisionAvoidance;
import com.badlogic.gdx.ai.steer.behaviors.Evade;
import com.badlogic.gdx.ai.steer.behaviors.Face;
import com.badlogic.gdx.ai.steer.behaviors.Flee;
import com.badlogic.gdx.ai.steer.behaviors.FollowPath;
import com.badlogic.gdx.ai.steer.behaviors.Interpose;
import com.badlogic.gdx.ai.steer.SteeringAcceleration;
import com.badlogic.gdx.ai.steer.SteeringBehavior;
import com.badlogic.gdx.ai.steer.behaviors.LookWhereYouAreGoing;
import com.badlogic.gdx.ai.steer.behaviors.PrioritySteering;
import com.badlogic.gdx.ai.steer.behaviors.Pursue;
import com.badlogic.gdx.ai.steer.behaviors.Seek;
import com.badlogic.gdx.ai.steer.behaviors.Separation;
import com.badlogic.gdx.ai.steer.behaviors.Wander;
import com.badlogic.gdx.ai.steer.proximities.RadiusProximity;
import com.badlogic.gdx.ai.steer.utils.paths.LinePath;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/** Sestavi prizor za izbrano gdx-ai vedenje. */
public final class Scenes {
    private Scenes() {
    }

    public static void populate(Scene scene) {
        switch (scene.type) {
            case SEEK:
                seek(scene);
                break;
            case FLEE:
                flee(scene);
                break;
            case ARRIVE:
                arrive(scene);
                break;
            case PURSUE:
                pursue(scene);
                break;
            case EVADE:
                evade(scene);
                break;
            case WANDER:
                wander(scene);
                break;
            case FACE:
                face(scene);
                break;
            case LOOK_WHERE_YOU_ARE_GOING:
                lookWhereYouAreGoing(scene);
                break;
            case FOLLOW_PATH:
                followPath(scene);
                break;
            case FLOCKING:
                flocking(scene);
                break;
            case COLLISION_AVOIDANCE:
                collisionAvoidance(scene);
                break;
            case INTERPOSE:
                interpose(scene);
                break;
            default:
                break;
        }
    }

    private static void seek(Scene scene) {
        SteeringAgent target = target(scene, scene.width * 0.72f, scene.height * 0.62f);
        SteeringAgent agent = agent(scene, scene.width * 0.28f, scene.height * 0.35f);
        agent.maxLinearSpeed = 240f;
        agent.maxLinearAcceleration = 900f;
        agent.behavior = new Seek<>(agent, target);
        followMouse(scene, target);
    }

    private static void flee(Scene scene) {
        SteeringAgent target = target(scene, scene.width * 0.5f, scene.height * 0.5f);
        SteeringAgent agent = agent(scene, scene.width * 0.5f, scene.height * 0.5f + 80f);
        agent.wrap = true;
        agent.clamp = false;
        agent.maxLinearSpeed = 220f;
        agent.maxLinearAcceleration = 800f;
        agent.behavior = new Flee<>(agent, target);
        followMouse(scene, target);
    }

    private static void arrive(Scene scene) {
        SteeringAgent target = target(scene, scene.width * 0.7f, scene.height * 0.55f);
        SteeringAgent agent = agent(scene, scene.width * 0.22f, scene.height * 0.3f);
        agent.maxLinearSpeed = 200f;
        agent.maxLinearAcceleration = 260f;
        Arrive<Vector2> arrive = new Arrive<>(agent, target);
        arrive.setArrivalTolerance(4f);
        arrive.setDecelerationRadius(170f);
        arrive.setTimeToTarget(0.12f);
        agent.behavior = arrive;
        followMouse(scene, target);
    }

    private static void pursue(Scene scene) {
        SteeringAgent quarry = wanderingTarget(scene, scene.width * 0.62f, scene.height * 0.58f, 70f);
        SteeringAgent pursuer = agent(scene, scene.width * 0.25f, scene.height * 0.3f);
        pursuer.color.set(0.1f, 0.42f, 0.95f, 1f);
        pursuer.maxLinearSpeed = 180f;
        pursuer.maxLinearAcceleration = 320f;
        pursuer.wrap = true;
        pursuer.clamp = false;
        Pursue<Vector2> pursue = new Pursue<>(pursuer, quarry);
        pursue.setMaxPredictionTime(1.2f);
        pursuer.behavior = pursue;
    }

    private static void evade(Scene scene) {
        SteeringAgent threat = wanderingTarget(scene, scene.width * 0.35f, scene.height * 0.45f, 95f);
        SteeringAgent evader = agent(scene, scene.width * 0.55f, scene.height * 0.62f);
        evader.color.set(0.05f, 0.65f, 0.28f, 1f);
        evader.maxLinearSpeed = 170f;
        evader.maxLinearAcceleration = 340f;
        evader.wrap = true;
        evader.clamp = false;
        Evade<Vector2> evade = new Evade<>(evader, threat);
        evade.setMaxPredictionTime(1.2f);
        evader.behavior = evade;
    }

    private static void wander(Scene scene) {
        SteeringAgent agent = agent(scene, scene.width * 0.5f, scene.height * 0.5f);
        agent.independentFacing = true;
        agent.wrap = true;
        agent.clamp = false;
        agent.maxLinearSpeed = 90f;
        agent.maxLinearAcceleration = 70f;
        agent.maxAngularSpeed = 5f;
        agent.maxAngularAcceleration = 10f;
        Wander<Vector2> wander = new Wander<>(agent);
        wander.setFaceEnabled(true);
        wander.setAlignTolerance(0.001f);
        wander.setDecelerationRadius(5f);
        wander.setTimeToTarget(0.1f);
        wander.setWanderOffset(90f);
        wander.setWanderRadius(40f);
        wander.setWanderRate(MathUtils.PI2 * 3f);
        agent.behavior = wander;
        scene.wander = wander;
    }

    private static void face(Scene scene) {
        SteeringAgent target = target(scene, scene.width * 0.7f, scene.height * 0.6f);
        SteeringAgent agent = agent(scene, scene.width * 0.42f, scene.height * 0.48f);
        agent.independentFacing = true;
        agent.orientation = MathUtils.PI;
        agent.maxAngularSpeed = 5f;
        agent.maxAngularAcceleration = 12f;
        Face<Vector2> face = new Face<>(agent, target);
        face.setAlignTolerance(0.04f);
        face.setDecelerationRadius(MathUtils.PI);
        face.setTimeToTarget(0.12f);
        agent.behavior = face;
        followMouse(scene, target);
    }

    private static void lookWhereYouAreGoing(Scene scene) {
        SteeringAgent target = target(scene, scene.width * 0.72f, scene.height * 0.55f);
        SteeringAgent agent = agent(scene, scene.width * 0.3f, scene.height * 0.4f);
        agent.independentFacing = true;
        agent.maxLinearSpeed = 150f;
        agent.maxLinearAcceleration = 260f;
        // Obrat hitrosti je počasnejši od pogleda, da nos dohiti rumeno črto in ne kaže nazaj.
        agent.maxAngularSpeed = 5f;
        agent.maxAngularAcceleration = 14f;
        Vector2 toTarget = new Vector2(target.position).sub(agent.position);
        agent.linearVelocity.set(toTarget).nor().scl(80f);
        agent.orientation = agent.vectorToAngle(agent.linearVelocity) + 1.6f;
        LookWhereYouAreGoing<Vector2> look = new LookWhereYouAreGoing<>(agent);
        look.setAlignTolerance(0.04f);
        look.setDecelerationRadius(1.2f);
        look.setTimeToTarget(0.1f);
        BlendedSteering<Vector2> blend = new BlendedSteering<>(agent);
        blend.add(new Seek<>(agent, target), 1f);
        blend.add(look, 1f);
        agent.behavior = blend;
        followMouse(scene, target);
    }

    private static void followPath(Scene scene) {
        float margin = 90f;
        scene.path.add(new Vector2(margin, margin));
        scene.path.add(new Vector2(scene.width - margin, margin));
        scene.path.add(new Vector2(scene.width - margin, scene.height - margin));
        scene.path.add(new Vector2(margin, scene.height - margin));
        scene.closedPath = true;

        LinePath<Vector2> line = new LinePath<>(scene.path, false);
        SteeringAgent agent = agent(scene, margin + 10f, margin);
        agent.maxLinearSpeed = 150f;
        agent.maxLinearAcceleration = 280f;
        agent.linearVelocity.set(120f, 0f);
        agent.orientation = 0f;
        FollowPath<Vector2, LinePath.LinePathParam> follow = new FollowPath<>(agent, line, 55f, 0.35f);
        follow.setArriveEnabled(false);
        follow.setDecelerationRadius(80f);
        follow.setTimeToTarget(0.1f);
        agent.behavior = follow;
        scene.follow = follow;
    }

    private static void flocking(Scene scene) {
        SteeringAgent target = target(scene, scene.width * 0.5f, scene.height * 0.5f);
        followMouse(scene, target);

        int count = 24;
        float margin = 40f;
        float minDistance = 32f;
        Array<SteeringAgent> boids = new Array<>();
        for (int i = 0; i < count; i++) {
            float x = margin;
            float y = margin;
            for (int attempt = 0; attempt < 16; attempt++) {
                x = MathUtils.random(margin, Math.max(margin + 1f, scene.width - margin));
                y = MathUtils.random(margin, Math.max(margin + 1f, scene.height - margin));
                boolean clear = true;
                for (int j = 0; j < boids.size; j++) {
                    if (boids.get(j).position.dst(x, y) < minDistance) {
                        clear = false;
                        break;
                    }
                }
                if (clear) break;
            }
            SteeringAgent boid = agent(scene, x, y);
            boid.boundingRadius = 12f;
            boid.maxLinearSpeed = 120f;
            boid.maxLinearAcceleration = 280f;
            boid.linearVelocity.set(MathUtils.random(-40f, 40f), MathUtils.random(-40f, 40f));
            if (!boid.linearVelocity.isZero(1f)) boid.orientation = boid.vectorToAngle(boid.linearVelocity);
            boid.color.fromHsv(MathUtils.random(360f), 0.88f, 0.78f);
            boids.add(boid);
        }

        for (int i = 0; i < boids.size; i++) {
            SteeringAgent boid = boids.get(i);
            RadiusProximity<Vector2> proximity = new RadiusProximity<>(boid, boids, 120f);
            Separation<Vector2> separation = new Separation<>(boid, proximity);
            // Jakost je decay / razdalja² in je omejena z največjim pospeškom. Pri 120000
            // se agenti močno odrinejo pod ~30 px in se umirijo okoli 45 px narazen.
            separation.setDecayCoefficient(120000f);
            Alignment<Vector2> alignment = new Alignment<>(boid, proximity);
            Cohesion<Vector2> cohesion = new Cohesion<>(boid, proximity);
            Arrive<Vector2> arrive = new Arrive<>(boid, target);
            arrive.setDecelerationRadius(150f);
            arrive.setArrivalTolerance(80f);
            arrive.setTimeToTarget(0.25f);
            BlendedSteering<Vector2> blend = new BlendedSteering<>(boid);
            blend.add(separation, 3.5f);
            blend.add(alignment, 0.8f);
            blend.add(cohesion, 0.4f);
            blend.add(arrive, 0.85f);
            boid.behavior = blend;
        }
    }

    private static void collisionAvoidance(Scene scene) {
        int lanes = 5;
        float bottom = 80f;
        float top = Math.max(bottom + 40f, scene.height - 80f);
        float gap = (top - bottom) / (lanes - 1);
        float leftX = 55f;
        float rightX = scene.width - 55f;
        Array<SteeringAgent> cars = new Array<>();

        for (int i = 0; i < lanes; i++) {
            float yLeft = bottom + i * gap;
            float yRight = yLeft + (i % 2 == 0 ? 0f : 26f);
            cars.add(patrol(scene, leftX, yLeft, rightX, new Color(0.1f, 0.42f, 0.95f, 1f)));
            cars.add(patrol(scene, rightX, yRight, leftX, new Color(0.05f, 0.62f, 0.22f, 1f)));
        }

        for (int i = 0; i < cars.size; i++) {
            SteeringAgent car = cars.get(i);
            RadiusProximity<Vector2> proximity = new RadiusProximity<>(car, cars, 120f);
            Arrive<Vector2> arrive = (Arrive<Vector2>) car.behavior;
            // Mešanje z Arrive izniči izogibanje: ostaneta nasprotna pospeška in par se vrti na mestu.
            // Izogibanje ima prednost, dokler je trk napovedan. Pri čelnem trku gdx-ai vleče samo nazaj,
            // zato HeadOnPass doda odmik v desno in se oba razideta na isto stran.
            PrioritySteering<Vector2> priority = new PrioritySteering<>(car, 0.001f);
            priority.add(new HeadOnPass(car, new CollisionAvoidance<>(car, proximity)));
            priority.add(arrive);
            car.behavior = priority;
        }
    }

    /**
     * Čelni trk v gdx-ai da pospešek naravnost nazaj. Skupaj z Arrive se ta dva izničita in agenta
     * ostaneta obrnjena drug proti drugemu. Ko je izogibanje skoraj nasprotno smeri vožnje, ga
     * nadomesti odmik v desno, da se par razide.
     */
    private static final class HeadOnPass extends SteeringBehavior<Vector2> {
        private static final float HEAD_ON = -0.8f;

        private final CollisionAvoidance<Vector2> avoidance;
        private final SteeringAcceleration<Vector2> inner = new SteeringAcceleration<>(new Vector2());
        private final Vector2 forward = new Vector2();

        HeadOnPass(SteeringAgent owner, CollisionAvoidance<Vector2> avoidance) {
            super(owner);
            this.avoidance = avoidance;
        }

        @Override
        protected SteeringAcceleration<Vector2> calculateRealSteering(SteeringAcceleration<Vector2> steering) {
            avoidance.calculateSteering(inner);
            steering.linear.set(inner.linear);
            steering.angular = 0f;
            if (steering.linear.isZero(1f)) return steering;

            SteeringAgent agent = (SteeringAgent) owner;
            if (agent.linearVelocity.len2() > 25f) forward.set(agent.linearVelocity).nor();
            else agent.angleToVector(forward, agent.orientation);

            if (steering.linear.dot(forward) > HEAD_ON * steering.linear.len()) return steering;

            float accel = agent.getMaxLinearAcceleration();
            steering.linear.set(forward.y, -forward.x).scl(accel * 0.92f);
            steering.linear.mulAdd(forward, -accel * 0.35f);
            steering.linear.limit(accel);
            return steering;
        }
    }

    private static SteeringAgent patrol(Scene scene, float x, float y, float goalX, Color color) {
        PointLocation goal = new PointLocation().set(goalX, y);
        goal.color.set(color);
        scene.markers.add(goal);

        SteeringAgent car = agent(scene, x, y);
        car.color.set(color);
        car.boundingRadius = 21f;
        car.drawRadius = true;
        car.maxLinearSpeed = 150f;
        car.maxLinearAcceleration = 420f;
        car.linearVelocity.set(goal.position).sub(car.position).nor().scl(90f);
        car.orientation = car.vectorToAngle(car.linearVelocity);

        Arrive<Vector2> arrive = new Arrive<>(car, goal);
        arrive.setDecelerationRadius(36f);
        arrive.setArrivalTolerance(10f);
        arrive.setTimeToTarget(0.1f);
        car.behavior = arrive;

        float leftX = 55f;
        float rightX = scene.width - 55f;
        car.afterUpdate = () -> {
            if (car.position.dst(goal.position) < 26f && car.linearVelocity.len2() < 50f * 50f) {
                goal.position.x = goal.position.x < scene.width * 0.5f ? rightX : leftX;
            }
        };
        return car;
    }

    private static void interpose(Scene scene) {
        SteeringAgent a = wanderingTarget(scene, scene.width * 0.3f, scene.height * 0.62f, 60f);
        a.color.set(0.95f, 0.35f, 0.05f, 1f);
        SteeringAgent b = wanderingTarget(scene, scene.width * 0.72f, scene.height * 0.4f, 50f);
        b.color.set(0.92f, 0.58f, 0.02f, 1f);

        SteeringAgent guard = agent(scene, scene.width * 0.5f, scene.height * 0.25f);
        guard.color.set(0.1f, 0.42f, 0.95f, 1f);
        guard.maxLinearSpeed = 210f;
        guard.maxLinearAcceleration = 420f;
        Interpose<Vector2> interpose = new Interpose<>(guard, a, b);
        interpose.setDecelerationRadius(100f);
        interpose.setArrivalTolerance(8f);
        interpose.setTimeToTarget(0.12f);
        guard.behavior = interpose;
    }

    private static SteeringAgent wanderingTarget(Scene scene, float x, float y, float speed) {
        SteeringAgent target = target(scene, x, y);
        target.independentFacing = true;
        target.wrap = true;
        target.clamp = false;
        target.maxLinearSpeed = speed;
        target.maxLinearAcceleration = 80f;
        target.maxAngularSpeed = 5f;
        target.maxAngularAcceleration = 10f;
        Wander<Vector2> wander = new Wander<>(target);
        wander.setFaceEnabled(false);
        wander.setWanderOffset(50f);
        wander.setWanderRadius(24f);
        wander.setWanderRate(MathUtils.PI2 * 2f);
        target.behavior = wander;
        return target;
    }

    private static void followMouse(Scene scene, SteeringAgent target) {
        scene.trackMouse = true;
        scene.mouseTarget = target;
    }

    private static SteeringAgent agent(Scene scene, float x, float y) {
        SteeringAgent agent = new SteeringAgent();
        agent.position.set(x, y);
        scene.agents.add(agent);
        return agent;
    }

    private static SteeringAgent target(Scene scene, float x, float y) {
        SteeringAgent target = new SteeringAgent();
        target.position.set(x, y);
        target.marker = SteeringAgent.Marker.TARGET;
        target.draggable = true;
        target.boundingRadius = 16f;
        target.color.set(0.95f, 0.3f, 0.05f, 1f);
        scene.agents.add(target);
        return target;
    }
}
