package ac.uk.reading.lindenmayer3d;

import java.util.Stack;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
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
import com.badlogic.gdx.math.collision.Ray;
import com.badlogic.gdx.utils.ScreenUtils;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
	
	private final int context = 0;
	
	private int year = 0;
	
	
	private static ModelBatch modelBatch;
	private SpriteBatch spriteBatch;
	private ModelBuilder modelBuilder;
	private MeshBuilder meshBuilder;
	private Model model;
	private Stack<ModelInstance> instances = new Stack<ModelInstance>();

	private static Environment environment;
	private Texture texture;
	
	private PerspectiveCamera camera;
	private FirstPersonCameraController controller;
	private static int FOV = 90;
	private float FPS;
	private BitmapFont font;
	
	private Lindenmayer l;
	private Texture grass;
	
	private Terrain t;
	private Mesh terrainMesh;
	
	private CellGrid cg;
	private int[] hoveredCell;
	
	private boolean hideTerrain, hideGrid;
	
	public static ModelBatch getModelBatch() {
		return modelBatch;
	}
	
	public static Environment getEnvironment() {
		return environment;
	}
	
	private Lindenmayer[] trees;
	
	@Override
	public void create() {
		this.FPS = 1000 / 30;
		font = new BitmapFont();
		
		//Set up camera
		camera = new PerspectiveCamera(FOV, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
		
		//Set up camera controls
		controller = new FirstPersonCameraController(camera);
		Gdx.input.setInputProcessor(controller);
		controller.update();
		
		//Set up environment
		environment = new Environment();
		environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.4f, 0.4f, 0.4f, 1f));
		environment.add(new DirectionalLight().set(0.8f, 0.8f, 0.8f, -1f, -0.8f, -0.2f));
		
		//Set up model
		modelBuilder = new ModelBuilder();
		modelBatch = new ModelBatch();
		spriteBatch = new SpriteBatch();
		texture =  new Texture(Gdx.files.internal("grass.png"));
		
		if (context == 0) { //Simulation
			int gridWidth = 50;
			int gridSize = 100;
			t = new Terrain(gridSize, gridWidth, gridSize * 1.4f);
			cg = new CellGrid(gridWidth, t.mesh);
			
			Vector3 center = getCenterOfTerrain(cg);
			Vector3 camFrom = new Vector3(center.x + gridSize/4, center.y + gridSize/4, center.z + gridSize/4);

			camera.position.set(camFrom);
			camera.lookAt(center);
		} else if (context == 1) { //Test
			camera.position.set(5,5,5);
			camera.lookAt(0,0,0);
			
			int numTrees = 8;
			trees = new Lindenmayer[numTrees];
			
			for (int i=0; i<numTrees; i++) {
				trees[i] = new Lindenmayer (new Point(0 + i * 6, 0, 0));
				trees[i].turtle.setGraphics(Main.getModelBatch(), Main.getEnvironment());
				for (int ii=0; ii<i; ii++)
					trees[i].next();
			}
				
		}
		
		camera.up.set(0, 1, 0);	   
		camera.near = 0.1f;
		camera.far = 500f;
		camera.update();

	}
	
	@Override
	public void resize(int width, int height) {
		//Updates the viewport for the camera.
		camera.viewportWidth = width;
		camera.viewportHeight = height;
		camera.update();
		controller.update();
	}
	
	

	private boolean simulate = false;
	private boolean showGrid = false;
	@Override
	public void render() {
		
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
		Gdx.gl.glClearColor(0.686f, 0.933f, 0.933f, 0f);
		
		Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
		Gdx.gl.glEnable(GL20.GL_CULL_FACE);
		//Gdx.gl.glCullFace(GL20.GL_BACK);
		
		controller.update();
		camera.update();
		
		if (context == 0) {
			if (Gdx.input.isKeyJustPressed(Keys.P)) {
				simulate = !simulate;
			}
			if (Gdx.input.isKeyJustPressed(Keys.G)) {
				showGrid = !showGrid;
			}
			
			
			
			
			
			getHighlightedCell();
			
			if (Gdx.input.isButtonJustPressed(com.badlogic.gdx.Input.Buttons.LEFT)) {
		        if (hoveredCell != null) {
		            cg.getCellAt(hoveredCell[0], hoveredCell[1]).plantTree();
		            System.out.println("Clicked on cell: " + hoveredCell[0] + ", " + hoveredCell[1]);
		        }
		    }
			
			if (simulate)
			year += cg.updateAutonoma();
			
			int size = 0;
			modelBatch.begin(camera);
			
			if(!hideTerrain)
			modelBatch.render(t.modelInstance, environment);
			
			if (hoveredCell != null)
		    modelBatch.render(cg.getCellAt(hoveredCell[0], hoveredCell[1]).square, environment);
			
			size = cg.render(modelBatch, environment);
			
			if (showGrid)
			cg.drawAll(modelBatch, environment);

			
			modelBatch.end();
			
			spriteBatch.begin();
			font.draw(spriteBatch, String.valueOf(Gdx.graphics.getFramesPerSecond()), 10, 10);
			font.draw(spriteBatch, String.valueOf(size), 10, 25);
			font.draw(spriteBatch, "Year " + String.valueOf(year), 10, 45);
			font.draw(spriteBatch, "Simulate " + String.valueOf(simulate), 10, 55);
			spriteBatch.end();
		} else if (context == 1) {
			modelBatch.begin(camera);
			
			for (int i =0; i < trees.length; i++)
				trees[i].draw();
			
			modelBatch.end();
		}
		
	}

	@Override
	public void dispose() {
		System.out.println("Disposing gdx");
		modelBatch.dispose();
		//cg.dispose();
		
		for (int i=0; i<trees.length; i++)
			trees[i].dispose();
	}
	
	
	private void getHighlightedCell() {
		// Ray picking logic
	    Vector3 mousePosition = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
	    Vector3 worldPosition = camera.unproject(mousePosition);

	    hoveredCell = null;
	    for (int w = 0; w < cg.grid.length; w++) {
	        for (int h = 0; h < cg.grid[w].length; h++) {
	            Cell cell = cg.getCellAt(w, h);
	            if (cell != null && isPointInsideCell(worldPosition, cell)) {
	            	if (!cell.isWater)
	            		hoveredCell = new int[] {w, h};
	                break;
	            }
	        }
	    }
	}
	
	
	public Vector3 getCenterOfTerrain(CellGrid cellGrid) {
	    int centerX = cellGrid.grid.length / 2;
	    int centerY = cellGrid.grid[0].length / 2;

	    Cell centerCell = cellGrid.getCellAt(centerX, centerY);
	    if (centerCell != null) {
	        float centerXPos = (centerCell.v1.x + centerCell.v2.x + centerCell.v3.x + centerCell.v4.x) / 4.0f;
	        float centerYPos = (centerCell.v1.y + centerCell.v2.y + centerCell.v3.y + centerCell.v4.y) / 4.0f;
	        float centerZPos = (centerCell.v1.z + centerCell.v2.z + centerCell.v3.z + centerCell.v4.z) / 4.0f;

	        return new Vector3(centerXPos, centerYPos, centerZPos);
	    }

	    return null; // Return null if the center cell is not found
	}

	
	private boolean isPointInsideCell(Vector3 point, Cell cell) {
	    // Create a ray from the camera through the cursor
	    Ray ray = camera.getPickRay(Gdx.input.getX(), Gdx.input.getY());

	    // Define the plane of the cell using three of its vertices
	    Vector3 v1 = new Vector3(cell.v1.x, cell.v1.y, cell.v1.z);
	    Vector3 v2 = new Vector3(cell.v2.x, cell.v2.y, cell.v2.z);
	    Vector3 v3 = new Vector3(cell.v3.x, cell.v3.y, cell.v3.z);
	    Vector3 v4 = new Vector3(cell.v4.x, cell.v4.y, cell.v4.z);

	    // Calculate the normal of the plane
	    Vector3 edge1 = v2.cpy().sub(v1);
	    Vector3 edge2 = v3.cpy().sub(v1);
	    Vector3 normal = edge1.crs(edge2).nor();

	    // Check if the ray intersects the plane
	    float t = ray.direction.dot(normal);
	    if (Math.abs(t) < 1e-6) {
	        return false; // Ray is parallel to the plane
	    }

	    float d = -normal.dot(v1);
	    float distance = -(normal.dot(ray.origin) + d) / t;

	    if (distance < 0) {
	        return false; // Intersection is behind the ray origin
	    }

	    // Calculate the intersection point
	    Vector3 intersection = ray.origin.cpy().add(ray.direction.cpy().scl(distance));

	    // Check if the intersection point is inside the cell (using barycentric coordinates)
	    return isPointInTriangle(intersection, v1, v2, v3) || isPointInTriangle(intersection, v1, v3, v4);
	}

	private boolean isPointInTriangle(Vector3 p, Vector3 a, Vector3 b, Vector3 c) {
	    Vector3 v0 = c.cpy().sub(a);
	    Vector3 v1 = b.cpy().sub(a);
	    Vector3 v2 = p.cpy().sub(a);

	    float dot00 = v0.dot(v0);
	    float dot01 = v0.dot(v1);
	    float dot02 = v0.dot(v2);
	    float dot11 = v1.dot(v1);
	    float dot12 = v1.dot(v2);

	    float invDenom = 1 / (dot00 * dot11 - dot01 * dot01);
	    float u = (dot11 * dot02 - dot01 * dot12) * invDenom;
	    float v = (dot00 * dot12 - dot01 * dot02) * invDenom;

	    return (u >= 0) && (v >= 0) && (u + v < 1);
	}
	
}
