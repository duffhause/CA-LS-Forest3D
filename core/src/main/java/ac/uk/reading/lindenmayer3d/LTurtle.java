package ac.uk.reading.lindenmayer3d;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Stack;
import java.util.function.Function;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelCache;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.model.Node;
import com.badlogic.gdx.graphics.g3d.utils.FirstPersonCameraController;
import com.badlogic.gdx.graphics.g3d.utils.MeshBuilder;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

public class LTurtle {

	private Point position;
	private Vector3 direction;
	private Color colour;
	private float width = 0.1f;
	
	private long attributes;
	private Environment environment;
	private ModelBatch batch;
	private ModelBuilder modelBuilder = new ModelBuilder();

	private ArrayList<ModelInstance> instances;
	private Stack<LTurtleState> stateStack;
	
	class LTurtleState {
		private Point position;
		private Vector3 direction;
		private Color colour;
		private float width;
		
		LTurtleState(Point p, Vector3 direction, float width, Color colour){
			this.position = p;
			this.direction = direction.cpy();
			this.colour = colour;
			this.width = width;
		}
		
		public Vector3 getDirection() {
			return this.direction;
		}
		
		public Point getPosition() {
			return this.position;
		}
		
		public Color getColour() {
			return this.colour;
		}
		
		public float getWidth() {
			return this.width;
		}
		
	}
	
	public LTurtle(Point p, Vector3 d) {
		this.stateStack = new Stack<LTurtleState>();
		this.instances = new ArrayList<ModelInstance>();
		
		this.position = p;
		this.direction = d;
		this.attributes = VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal;
		this.width = 0.16f;
		
	}
	
	public LTurtle(Point position) {
		this(position, new Vector3(0,1,0));
	}
	
	
	public LTurtle() {
		this(new Point(0,0,0), new Vector3 (0f,1f,0f));
	}
	
	public void dispose() {
		for (int i=0; i<instances.size(); i++) {
			ModelInstance m = instances.get(i);
			m.model.dispose();
			m = null;
			
		}
		instances.clear();
		stateStack.clear();
		
	}
	
	public void setGraphics(ModelBatch b, Environment e) {
		this.batch = b;
		this.environment = e;
	}
	
	public void begin() {
		dispose();
		push();
	}
	
	public void draw() {
		for (int i=0; i<instances.size(); i++) {
			batch.render(instances.get(i), environment);
		}
	}
	
	public void end() {
		pop();		
	}
		
	private LTurtleState getSaveState() {
		return new LTurtleState(this.position, this.direction, this.width, this.colour);
	}
	
	private void setSaveState(LTurtleState state) {
		this.position = state.getPosition();
		this.direction = state.getDirection();
		this.width = state.getWidth();
	}
	
	public void push() {
		stateStack.push(getSaveState());
	}
	
	public void pop() {
		LTurtleState pop = stateStack.pop();
		setSaveState(pop);
	}

	public void rotX(float angle) {
		float x = this.direction.x, y = this.direction.y, z = this.direction.z;
		
		this.direction.y = (float) (y * Math.cos(angle) - z * Math.sin(angle));
		this.direction.z = (float) (y * Math.sin(angle) + z * Math.cos(angle));
		
		this.direction.nor();
    }

    public void invRotX(float angle) {
        rotX(-angle);
    }

    public void rotY(float angle) {
    	float x = this.direction.x, y = this.direction.y, z = this.direction.z;
    	
    	this.direction.x = (float) (x * Math.cos(angle) + z * Math.sin(angle));
        this.direction.z = (float) (-x * Math.sin(angle) + z * Math.cos(angle));
        
        this.direction.nor();
    }

    public void invRotY(float angle) {
        rotY(-angle);
    }

    public void rotZ(float angle) {
    	float x = this.direction.x, y = this.direction.y, z = this.direction.z;
    	
    	this.direction.x = (float) (x * Math.cos(angle) - y * Math.sin(angle));
    	this.direction.y = (float) (x * Math.sin(angle) + y * Math.cos(angle));
    	
    	this.direction.nor();

    }

    public void invRotZ(float angle) {
        rotZ(-angle);
    }
    
    public void reverse() {
    	//this.rotX((float) Math.toRadians(180));
    	this.rotY((float) Math.toRadians(180));
    	//this.rotZ((float) Math.toRadians(180));
    }
    
    public void draw (float distance) {
    	
		Material material = new Material(ColorAttribute.createDiffuse(this.colour));

		Model model = modelBuilder.createCylinder(width, distance, width, 5, material, this.attributes);
		for (Node n : model.nodes) {
		    // Move the cylinder up so its base is at the origin
		    n.translation.set(0, distance/2, 0);
		    n.calculateTransforms(true);
		}
		 
		
		ModelInstance instance = new ModelInstance(model);
		
		// Create rotation matrix to align with direction vector
	    Quaternion rotation = new Quaternion();
	    rotation.setFromCross(new Vector3(0, 1, 0), this.direction);
	    
		Matrix4 customMatrix = new Matrix4();

		// Apply the rotation and translation to the matrix
		customMatrix.idt(); // Reset matrix to identity
		
		customMatrix.translate(this.position.x, this.position.y, this.position.z);
		customMatrix.rotate(rotation);
				
		instance.transform.set(customMatrix);

		instances.add(instance);

		calculateNewPosition(distance);
		this.width *= 0.7;
	}
    
    public void leaf (float distance) {
    	this.colour = new Color(MathUtils.random(0f, 0.4f), MathUtils.random(0.6f, 1f), MathUtils.random(0f, 0.4f), 1f);

		Material material = new Material(ColorAttribute.createDiffuse(this.colour));
		
		Model model = modelBuilder.createCone(0.2f, distance, 0.2f, 2, material, attributes);

		for (Node n : model.nodes) {
		    // First move the cylinder up so its base is at the origin
		    n.translation.set(0, distance/2, 0);
		    n.calculateTransforms(true);
		}
		 
		
		ModelInstance instance = new ModelInstance(model);
		
		// Create rotation matrix to align with direction vector
	    Quaternion rotation = new Quaternion();
	    rotation.setFromCross(new Vector3(0, 1, 0), this.direction);
	    
		Matrix4 customMatrix = new Matrix4();

		// Apply the rotation and translation to the matrix
		customMatrix.idt(); // Reset matrix to identity
		
		customMatrix.translate(this.position.x, this.position.y, this.position.z);
		customMatrix.rotate(rotation);
		
		// Add 90-degree rotation on the X-axis
	    customMatrix.rotate(Vector3.X, 90);
	    
	    float randomYRotation = MathUtils.random(0f, 360f);
	    customMatrix.rotate(Vector3.Z, randomYRotation);
				
		instance.transform.set(customMatrix);

		instances.add(instance);

		//calculateNewPosition(distance);
		this.colour = Color.BROWN;
	}
    
    public void fruit (float distance) {
    	this.colour = Color.RED;

		Material material = new Material(ColorAttribute.createDiffuse(this.colour));
		
		Model model = modelBuilder.createSphere(
				distance, distance, distance, // Dimensions of the sphere
		        5, 5,                    // Low-poly divisions
		        material, attributes);

		for (Node n : model.nodes) {
		    // First move the cylinder up so its base is at the origin
		    n.translation.set(0, distance/2, 0);
		    n.calculateTransforms(true);
		}
		 
		
		ModelInstance instance = new ModelInstance(model);
		
		// Create rotation matrix to align with direction vector
	    Quaternion rotation = new Quaternion();
	    rotation.setFromCross(new Vector3(0, 1, 0), this.direction);
	    
		Matrix4 customMatrix = new Matrix4();

		// Apply the rotation and translation to the matrix
		customMatrix.idt(); // Reset matrix to identity
		
		customMatrix.translate(this.position.x, this.position.y, this.position.z);
		customMatrix.rotate(rotation);
				
		instance.transform.set(customMatrix);

		instances.add(instance);

		//calculateNewPosition(distance);
		this.colour = Color.BROWN;
	}
   
	
	public void setColour(int c) {
		//System.out.println(c);
		//this.colour.set(c);
	}
	
	public void setWidth(float w) {
		this.width = w;
	}
	
	private void calculateNewPosition(float length) {
		// Normalize the direction vector
	    Vector3 normalizedDirection = new Vector3(direction).nor();

	    // Scale by the distance
	    Vector3 displacement = normalizedDirection.scl(length);

	    // Compute new position
	    float newX = position.x + displacement.x;
	    float newY = position.y + displacement.y;
	    float newZ = position.z + displacement.z;
	    
	    this.position = new Point(newX, newY, newZ);
	}

}
