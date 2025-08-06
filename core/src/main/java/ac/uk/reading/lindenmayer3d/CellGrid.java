package ac.uk.reading.lindenmayer3d;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.utils.NumberUtils;

class CellGrid {
	public Cell[][] grid;
	
	private Vert[] verts;
	
	private int width;
	private int height;
	private long lastUpdateTime;

	class Vert{
		public Point position;
		public boolean isWater;
		
		Vert(){
			position = new Point();
			isWater = false;
		}
	}
	
	private void loadTerrainData(Mesh terrainMesh) {
		//Total number of floats
		int numVerts = terrainMesh.getNumVertices() * 9;
		float[] vertArr = new float[numVerts];
		
		//Amount of verticies
		verts = new Vert[numVerts / 4];
		terrainMesh.getVertices(vertArr);
		
		int i = 0;
		int index = 0;
		
		//Get basic information from terrain mesh
		while (i < numVerts) {
			
			verts[index] = new Vert();
			verts[index].position.x = vertArr[i++];
			verts[index].position.y = vertArr[i++];
			verts[index].position.z = vertArr[i++];
			
			i+=3;
			
			Color unpackedColor = new Color();
			Color.abgr8888ToColor(unpackedColor, NumberUtils.floatToIntColor(vertArr[i++]));
			
			if (unpackedColor.toString().equals("0000ffff"))
				verts[index].isWater = true;
			
			i+=2;
			index++;
		}
	}
	
	private void generateResource() {
	    // Initialize grid
	    grid = new Cell[width][height];

	    // Initialize cells
	    for (int w = 0; w < width - 1; w++) {
	        for (int h = 0; h < height - 1; h++) {
	            int topLeft = w * height + h;
	            int topRight = topLeft + 1;
	            int bottomLeft = topLeft + height;
	            int bottomRight = bottomLeft + 1;

	            boolean isWater = verts[topLeft].isWater || verts[topRight].isWater || verts[bottomLeft].isWater || verts[bottomRight].isWater;

	            grid[w][h] = new Cell(
	                verts[topLeft].position,
	                verts[topRight].position,
	                verts[bottomLeft].position,
	                verts[bottomRight].position,
	                isWater
	            );

	            // Set initial water level for water cells
	            if (isWater) {
	                grid[w][h].waterLevel = 32;
	            } else {
	                grid[w][h].waterLevel = 0;
	            }
	        }
	    }

	    // Propagate water levels using BFS
	    boolean[][] visited = new boolean[width][height];
	    Queue<int[]> queue = new LinkedList<>();

	    // Add all water cells to the queue
	    for (int w = 0; w < width - 1; w++) {
	        for (int h = 0; h < height - 1; h++) {
	            if (grid[w][h].isWater) {
	                queue.add(new int[] {w, h});
	                visited[w][h] = true;
	            }
	        }
	    }

	    // BFS to propagate water levels
	    int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
	    while (!queue.isEmpty()) {
	        int[] cell = queue.poll();
	        int x = cell[0];
	        int y = cell[1];
	        int currentWaterLevel = grid[x][y].waterLevel;

	        for (int[] dir : directions) {
	            int nx = x + dir[0];
	            int ny = y + dir[1];

	            if (nx >= 0 && nx < width - 1 && ny >= 0 && ny < height - 1 && !visited[nx][ny]) {
	                int newWaterLevel = currentWaterLevel - 1;
	                if (newWaterLevel > 0) {
	                    grid[nx][ny].waterLevel = newWaterLevel;
	                    queue.add(new int[] {nx, ny});
	                    visited[nx][ny] = true;
	                }
	            }
	        }
	    }

	    // Set resource levels based on water levels and elevation changes
	    for (int w = 0; w < width - 1; w++) {
	        for (int h = 0; h < height - 1; h++) {
	            Cell cell = grid[w][h];

	         // Set potassium level based on water level and elevation changes
	            float elevationChange = Math.abs(cell.v1.y - cell.v3.y); // Example elevation difference
	            //float normalizedElevation = Math.min(elevationChange / 32.0f, 1.0f); // Normalize elevation change
	            
	            System.out.println("Elevation change: " + elevationChange);
	            //System.out.println("Normalized elevation: " + normalizedElevation);

	            // Weight water level to account for 30% and elevation change for 70%
	            float waterWeight = 0.5f;
	            float elevationWeight = 0.5f;

	            cell.potassiumLevel = (int) ((waterWeight * (cell.waterLevel * 3)) + (elevationWeight * (1.0f - elevationChange) * 32));

	            // Ensure potassium level does not exceed the maximum of 100
	            cell.potassiumLevel = Math.min(cell.potassiumLevel, 100);
	         
	            cell.square = cell.createRectangleModelInstance(cell.v1, cell.v2, cell.v3, cell.v4);
	        }
	    }
	}

	public CellGrid(int width, Mesh terrainMesh) {
		lastUpdateTime = System.currentTimeMillis();
		
		height = width;
		this.width = width;
		
		
		loadTerrainData(terrainMesh);
		generateResource();
		verts = null;
		System.gc();
	}
	
	public int render(ModelBatch modelBatch, Environment environment) {
		int totalSize = 0;
		for (int w = 0; w < width - 1; w++) {
			for (int h = 0; h < height - 1; h++) {
				if (grid[w][h] != null) {
					totalSize += grid[w][h].tree.draw();
				}
			}
		}
		return totalSize;
	}
	
	public void drawAll(ModelBatch modelBatch, Environment environment) {
		for (int w = 0; w < width - 1; w++) {
			for (int h = 0; h < height - 1; h++) {
				if (grid[w][h] != null) {
					if (!grid[w][h].isWater)
					modelBatch.render(grid[w][h].square, environment);
				}
			}
		}
	}
	
	public void dispose() {
		for (int w = 0; w < width - 1; w++) {
			for (int h = 0; h < height - 1; h++) {
				/*if (populationGrid[w][h] != null) {

					// Render the tree if it exists
					if (populationGrid[w][h].tree != null) {
						populationGrid[w][h].tree.dispose();
					}
					populationGrid[w][h] = null;
				}*/
			}
		}
	}
	
	public Cell getCellAt(int x, int y) {
		if (x >= 0 && x < width && y >= 0 && y < height) {
			return grid[x][y];
		}
		return null;
	}
	
	
	public int[] getRandomNeighbour(int x, int y) {
	    // Define the relative positions of the 8 neighbors
	    int[][] directions = {
	        {-1, 0}, 
	        {0, -1},
	        {0, 1},  
	        {1, 0}
	    };

	    List<int[]> validNeighbours = new ArrayList<>();

	    // Check each direction to ensure it's within bounds
	    for (int[] dir : directions) {
	        int nx = x + dir[0];
	        int ny = y + dir[1];

	        if (nx >= 0 && nx < width - 1 && ny >= 0 && ny < height - 1) {
	        	if (!grid[nx][ny].isWater)
	        		validNeighbours.add(new int[] {nx, ny});
	        }
	    }

	    // If no valid neighbors, return null
	    if (validNeighbours.isEmpty()) {
	        return null;
	    }

	    // Select a random neighbor from the valid ones
	    Random random = new Random();
	    return validNeighbours.get(random.nextInt(validNeighbours.size()));
    }
	
	public List<Cell> getNeighbours(int x, int y) {
	    // Define the relative positions of the 8 neighbors
	    int[][] directions = {
	        {-1, 0}, 
	        {0, -1},
	        {0, 1},  
	        {1, 0}
	    };

	    List<Cell> validNeighbours = new ArrayList<>();

	    // Check each direction to ensure it's within bounds
	    for (int[] dir : directions) {
	        int nx = x + dir[0];
	        int ny = y + dir[1];

	        if (nx >= 0 && nx < width - 1 && ny >= 0 && ny < height - 1) {
	        	if (!grid[nx][ny].isWater)
	        		validNeighbours.add( getCellAt(nx, ny) );
	        }
	    }


	    return validNeighbours;
    }
	
	private Cell[][] deepCopyGrid(Cell[][] grid) {
	    int rows = grid.length;
	    int cols = grid[0].length;
	    Cell[][] newGrid = new Cell[rows][cols];

	    for (int i = 0; i < rows - 1; i++) {
	        for (int j = 0; j < cols - 1; j++) {
	            newGrid[i][j] = grid[i][j].clone(); // Use the clone method
	        }
	    }

	    return newGrid;
	}
	
	public int updateAutonoma() {
		if (System.currentTimeMillis() - lastUpdateTime < 500)
			return 0;
		
		//Initlise new grid
		Cell[][] newGrid = deepCopyGrid(grid);

	    for (int w = 0; w < width - 1; w++) {
	        for (int h = 0; h < height - 1; h++) {
	            Cell cell = grid[w][h];
	            Cell newCell = newGrid[w][h];
	            
	            if (cell.hasSeed && !cell.planted && cell.potassiumLevel > 40) {
	            	newCell.planted = true;
        			newCell.plantTree();
        		}
	            
	        	//Tree Sustenance
	        	if (cell.planted) {
	        		        		
	        		//Take resources
	        		int requiredPotassium = cell.tree.getRequiredPotassium();
	        		if (cell.potassiumLevel >= requiredPotassium) {
	        			newCell.tree.storedPotassium += requiredPotassium;
	        			newCell.potassiumLevel -= requiredPotassium;
	        		} else {
	        			newCell.tree.storedPotassium += cell.potassiumLevel;
	        			newCell.potassiumLevel = 0;
	        		}
	        		
	        		if (cell.tree.canGrow()) {
	        			
	        			newCell.tree.next();
	        		}
	        		
	        		cell.tree.burn();
	        		
	        		if (cell.tree.canReproduce()) {
	        			int[] rN = getRandomNeighbour(w, h);
	        			if (!newGrid[rN[0]][rN[1]].planted)
	        				newGrid[rN[0]][rN[1]].hasSeed = true;
	        		}
	        		
	        		//Resource Production
	        		if (cell.tree.storedPotassium > 5) {
	        			newCell.potassiumLevel += Math.floor(cell.tree.biomass / 100);
	        		}
	        		
	        		cell.tree.storedPotassium += Math.floor(cell.tree.biomass / 10);
	        		
	        		if ((cell.tree.storedPotassium < 0) || (cell.tree.isMaxAge())) {
	        			newCell.potassiumLevel += cell.tree.age * 3;
	        			newCell.tree.dispose();
	        			newCell.tree = null;
	        			newCell.initLS();
	        			newCell.planted = false;
	        			newCell.hasSeed = true;
	        		}
	        		
	        		newCell.tree.age++;
	        		newCell.potassiumLevel = Math.min(newCell.potassiumLevel, 100);
	        		newCell.tree.storedPotassium = Math.min(newCell.tree.storedPotassium, 200);
	        		
	        		
	        		//Resource Spread
	        		int[] rN = getRandomNeighbour(w, h);
	        		if (getCellAt(rN[0], rN[1]).potassiumLevel < cell.potassiumLevel) {
	        			int donateAmount = cell.potassiumLevel / 5;
	        			
	        			getCellAt(rN[0], rN[1]).potassiumLevel += donateAmount * 4;
	        			cell.potassiumLevel -= donateAmount * 4;
	        		}
	        	}
	        	
	        	
	    	
	        	newGrid[w][h].square = newGrid[w][h].createRectangleModelInstance();
	    	}
	    }
	    
	    //grid = null;
	    grid = newGrid;
	    
	    lastUpdateTime = System.currentTimeMillis();
	    return 1;
		
	}


}