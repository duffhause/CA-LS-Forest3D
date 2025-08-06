package ac.uk.reading.lindenmayer3d;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Vector3;

public class Cell {
	public boolean isWater;
	public int waterLevel;
	public int potassiumLevel;
	
	public Lindenmayer tree;
	public boolean planted = false;
	public boolean hasSeed = false;
	
	public Point v1, v2, v3, v4;
	public ModelInstance square;
	
	Cell(Point v1, Point v2, Point v3, Point v4, boolean isWater){
		this.isWater = isWater;
		this.v1 = v1;
		this.v2 = v2;
		this.v3 = v3;
		this.v4 = v4;
		
		this.initLS();
		
	}
	
	public void initLS() {
		float random1 = (float) Math.random();
		float random2 = (float) Math.random();

		// Ensure the random point is within the bounds of the quadrilateral
		if (random1 + random2 > 1) {
		    random1 = 1 - random1;
		    random2 = 1 - random2;
		}

		// Calculate the random position within the cell
		float centerX = v1.x + random1 * (v2.x - v1.x) + random2 * (v4.x - v1.x);
		float centerY = v1.y + random1 * (v2.y - v1.y) + random2 * (v4.y - v1.y);
		float centerZ = v1.z + random1 * (v2.z - v1.z) + random2 * (v4.z - v1.z);

		// Initialize the tree at the random position
		tree = new Lindenmayer(new Point(centerX, centerY, centerZ));
	}
	
	public void plantTree() {
		this.planted = true;
	    //tree.setProductions();
	    //tree.setControls();
	    
	    tree.turtle.setGraphics(Main.getModelBatch(), Main.getEnvironment());
	}
	
	public ModelInstance createRectangleModelInstance(Point p1, Point p2, Point p3, Point p4) {
		ModelBuilder modelBuilder = new ModelBuilder();
	    modelBuilder.begin();
	    Gdx.gl.glLineWidth(5);

	    // Use blue color if the cell is water, otherwise white
	    Color cellColor;
	    if (isWater) {
	        cellColor = Color.BLUE;
	    } else {
	    	float ratio = potassiumLevel / 100.0f; // Normalize water level to a range of 0.0 to 1.0
	        cellColor = new Color(1.0f - ratio, ratio, 0.0f, 1.0f); // Interpolate between red and green
	    }

	    Material material = new Material(ColorAttribute.createDiffuse(cellColor));
	    MeshPartBuilder builder = modelBuilder.part(
	        "rectangleOutline", 
	        GL20.GL_LINES, 
	        VertexAttributes.Usage.Position, 
	        material
	    );

	    // Add lines between each pair of points (outline)
	    builder.line(new Vector3(p1.x, p1.y, p1.z), new Vector3(p2.x, p2.y, p2.z));
	    builder.line(new Vector3(p2.x, p2.y, p2.z), new Vector3(p4.x, p4.y, p4.z));
	    builder.line(new Vector3(p4.x, p4.y, p4.z), new Vector3(p3.x, p3.y, p3.z));
	    builder.line(new Vector3(p3.x, p3.y, p3.z), new Vector3(p1.x, p1.y, p1.z));
	    builder.line(new Vector3(p1.x, p1.y, p1.z), new Vector3(p4.x, p4.y, p4.z));

	    Model model = modelBuilder.end();
	    return new ModelInstance(model);
	}
	
	public ModelInstance createRectangleModelInstance() {
		return createRectangleModelInstance(this.v1, this.v2, this.v3, this.v4);
	}
	
	public Cell clone() {
	    // Create a new Cell with the same properties
	    Cell clonedCell = new Cell(this.v1, this.v2, this.v3, this.v4, this.isWater);
	    clonedCell.waterLevel = this.waterLevel;
	    clonedCell.potassiumLevel = this.potassiumLevel;
	    clonedCell.planted = this.planted;
	    clonedCell.hasSeed = this.hasSeed;

	    // Deep copy the tree if it exists
	    if (this.tree != null) {
	        clonedCell.tree = this.tree;
	    }

	    return clonedCell;
	}
}
