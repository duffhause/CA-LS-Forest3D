package ac.uk.reading.lindenmayer3d;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.model.Node;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.github.czyzby.noise4j.map.Grid;
import com.github.czyzby.noise4j.map.generator.noise.NoiseGenerator;
import com.github.czyzby.noise4j.map.generator.util.Generators;

public class Terrain {
    public Grid grid;
    
    private final NoiseGenerator noiseGenerator;
    
    public ModelInstance modelInstance;
    public Mesh mesh;
    
    private float magnitude;
    
    Terrain(int size, int chunks, float mag){
    	this.magnitude = mag;
        Pixmap mapData = new Pixmap(chunks, chunks, Format.RGBA8888);
    	
    	grid = new Grid(chunks);
        
    	noiseGenerator = new NoiseGenerator();
        noiseStage(grid, noiseGenerator, 32, 0.6f);
        noiseStage(grid, noiseGenerator, 16, 0.2f);
        noiseStage(grid, noiseGenerator, 8, 0.1f);
        noiseStage(grid, noiseGenerator, 4, 0.1f);
        noiseStage(grid, noiseGenerator, 1, 0.05f);
        
        final Color color = new Color();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                final float cell = grid.get(x, y);
                color.set(cell, cell, cell, 1f);
                mapData.drawPixel(x, y, Color.rgba8888(color));
            }
        }
        
        //mapData = generateRivers(mapData, 50f);
        
        HeightField field = new HeightField(size, mapData, mag);
        mesh = field.mesh;
		
		ModelBuilder builder = new ModelBuilder();
		builder.begin();
		builder.part("Terrain", field.mesh, GL20.GL_TRIANGLES, field.material);
		Model model = builder.end();
		modelInstance = new ModelInstance(model);

    }
    
    private static void noiseStage(final Grid grid, final NoiseGenerator noiseGenerator, final int radius,
            final float modifier) {
        noiseGenerator.setRadius(radius);
        noiseGenerator.setModifier(modifier);
        // Seed ensures randomness, can be saved if you feel the need to
        // generate the same map in the future.
        noiseGenerator.setSeed(Generators.rollSeed());
        noiseGenerator.generate(grid);
    }
     
}
