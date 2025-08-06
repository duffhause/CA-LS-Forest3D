package ac.uk.reading.lindenmayer3d;


import java.nio.Buffer;
import java.nio.ByteBuffer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.utils.MeshBuilder;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder.VertexInfo;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.GdxRuntimeException;

class HeightField {
    public Mesh mesh;
    public Texture texture;
    public Material material;

    private final int width;
    private final int height;
    private final int vertexSize = 9; // x, y, z, nx, ny, nz, u, v
    private final float magnitude;

    HeightField(int size, Pixmap heightmap, float magnitude) {
    	this.magnitude = magnitude;
    	String textureFile = "grass.png";
    	 // Load texture
        texture = new Texture(Gdx.files.internal(textureFile));
        // Set texture to repeat (tile) in both directions
        texture.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);

        // Create material with the texture
        material = new Material(TextureAttribute.createDiffuse(texture));
        
        
        width = heightmap.getWidth();
        height = heightmap.getHeight();
        int numVertices = width * height;
        int numIndices = (width - 1) * (height - 1) * 6;

        mesh = new Mesh(true, numVertices, numIndices,
        		new VertexAttribute(Usage.Position, 3, ShaderProgram.POSITION_ATTRIBUTE),
        		new VertexAttribute(Usage.Normal, 3, ShaderProgram.NORMAL_ATTRIBUTE),
        		new VertexAttribute(Usage.ColorPacked, 4, ShaderProgram.COLOR_ATTRIBUTE),
        		new VertexAttribute(Usage.TextureCoordinates, 2, ShaderProgram.TEXCOORD_ATTRIBUTE + "0"));

        generateField(size, heightmap);
        
        
    }

    private void generateField(int size, Pixmap heightmap) {
        float[] vertices = new float[width * height * vertexSize];

        float xSize = size / (float)(width - 1);
        float ySize = size / (float)(height - 1);
        
        //Used to centre the terrain
        float xOffset = (width - 1) * xSize / 2.0f;
        float zOffset = (height - 1) * ySize / 2.0f;
        
        // First pass: generate positions and texture coordinates
        int vertexIndex = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Calculate the x, z position in 3D space
                float xPos = x * xSize - xOffset;
                float zPos = y * ySize - zOffset;
                
                // Get the height value from the heightmap
                Color color = new Color();
                Color.rgba8888ToColor(color, heightmap.getPixel(x, y));
                
                boolean isRiver = color.r <= 0.5f;
                
                float yPos = color.r * magnitude; // For grayscale, r = g = b
                
                if (isRiver) yPos = 0.5f * magnitude;
                
                // Position
                vertices[vertexIndex++] = xPos;  // x
                vertices[vertexIndex++] = yPos;  // y (height)
                vertices[vertexIndex++] = zPos;  // z
                
                // Normals (placeholder, will be calculated later)
                vertices[vertexIndex++] = 0;     // nx
                vertices[vertexIndex++] = 1;     // ny
                vertices[vertexIndex++] = 0;     // nz
                
                Color terrainColor = new Color();
                float brightness = yPos / magnitude; // Normalize yPos to a range of 0.0 to 1.0
                
                if (isRiver) { // Example threshold for river areas
                    terrainColor = Color.BLUE;
                } else {
                	if (yPos < magnitude * 0.3f) {
                        terrainColor.set(0.0f, 0.8f * brightness, 0.0f * brightness, 1.0f); // Dark green for low areas
                    } else if (yPos < magnitude * 0.7f) {
                        terrainColor.set(0.6f * brightness, 0.4f * brightness, 0.2f * brightness, 1.0f); // Dark brown for mid areas
                    } else {
                        terrainColor.set(1.0f * brightness, 1.0f * brightness, 1.0f * brightness, 1.0f); // Light white for peaks
                    }
                }
                
                
                vertices[vertexIndex++] = terrainColor.toFloatBits();
                
                // Texture coordinates
                vertices[vertexIndex++] = x / (float)(width - 1) * 100;  // u
                vertices[vertexIndex++] = y / (float)(height - 1) * 100;  // v
                
                
                
            }
        }
        
        // Second pass: calculate normals
        // We'll use the cross product of neighboring vertices
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Calculate normals by averaging the normals of adjacent faces
                Vector3 normal = calculateNormalAt(x, y, width, height, xSize, ySize, vertices);
                
                // Store the normal
                int vIndex = (y * width + x) * vertexSize + 3; // +3 to skip to normal coords
                vertices[vIndex] = normal.x;
                vertices[vIndex + 1] = normal.y;
                vertices[vIndex + 2] = normal.z;
            }
        }
        
        // Create indices
        short[] indices = new short[(width - 1) * (height - 1) * 6];
        int index = 0;
        
        for (int y = 0; y < height - 1; y++) {
            for (int x = 0; x < width - 1; x++) {
                // Calculate the indices for the corners of each grid cell
                short topLeft = (short)(y * width + x);
                short topRight = (short)(y * width + (x + 1));
                short bottomLeft = (short)((y + 1) * width + x);
                short bottomRight = (short)((y + 1) * width + (x + 1));
                
                // First triangle (top-left, bottom-left, top-right)
                indices[index++] = topLeft;
                indices[index++] = bottomLeft;
                indices[index++] = topRight;
                
                // Second triangle (top-right, bottom-left, bottom-right)
                indices[index++] = topRight;
                indices[index++] = bottomLeft;
                indices[index++] = bottomRight;
            }
        }
        
        mesh.setVertices(vertices);
        mesh.setIndices(indices);

    }
    
    
    private Vector3 calculateNormalAt(int x, int y, int width, int height, float xSize, float ySize, float[] vertices) {
        Vector3 normal = new Vector3(0, 0, 0);
        int count = 0;
        
        // Helper vectors for cross product calculation
        Vector3 v1 = new Vector3();
        Vector3 v2 = new Vector3();
        Vector3 v3 = new Vector3();
        Vector3 temp = new Vector3();
        
        // Check surrounding vertices to calculate normals from triangles
        // We'll check the 6 triangles that this vertex could be part of
        
        // Get position of current vertex
        int vIndex = (y * width + x) * vertexSize;
        v1.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
        
        // Triangle 1: current, right, bottom-right
        if (x < width - 1 && y < height - 1) {
            // Right vertex
            vIndex = (y * width + (x + 1)) * vertexSize;
            v2.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
            
            // Bottom-right vertex
            vIndex = ((y + 1) * width + (x + 1)) * vertexSize;
            v3.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
            
            temp.set(v2).sub(v1).crs(v3.cpy().sub(v1)).nor();
            normal.add(temp);
            count++;
        }
        
        // Triangle 2: current, bottom-right, bottom
        if (x < width - 1 && y < height - 1) {
            // Bottom-right vertex
            vIndex = ((y + 1) * width + (x + 1)) * vertexSize;
            v2.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
            
            // Bottom vertex
            vIndex = ((y + 1) * width + x) * vertexSize;
            v3.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
            
            temp.set(v2).sub(v1).crs(v3.cpy().sub(v1)).nor();
            normal.add(temp);
            count++;
        }
        
        // Triangle 3: current, bottom, left
        if (x > 0 && y < height - 1) {
            // Bottom vertex
            vIndex = ((y + 1) * width + x) * vertexSize;
            v2.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
            
            // Left vertex
            vIndex = (y * width + (x - 1)) * vertexSize;
            v3.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
            
            temp.set(v2).sub(v1).crs(v3.cpy().sub(v1)).nor();
            normal.add(temp);
            count++;
        }
        
        // Triangle 4: current, left, top-left
        if (x > 0 && y > 0) {
            // Left vertex
            vIndex = (y * width + (x - 1)) * vertexSize;
            v2.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
            
            // Top-left vertex
            vIndex = ((y - 1) * width + (x - 1)) * vertexSize;
            v3.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
            
            temp.set(v2).sub(v1).crs(v3.cpy().sub(v1)).nor();
            normal.add(temp);
            count++;
        }
        
        // Triangle 5: current, top-left, top
        if (x > 0 && y > 0) {
            // Top-left vertex
            vIndex = ((y - 1) * width + (x - 1)) * vertexSize;
            v2.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
            
            // Top vertex
            vIndex = ((y - 1) * width + x) * vertexSize;
            v3.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
            
            temp.set(v2).sub(v1).crs(v3.cpy().sub(v1)).nor();
            normal.add(temp);
            count++;
        }
        
        // Triangle 6: current, top, top-right
        if (x < width - 1 && y > 0) {
            // Top vertex
            vIndex = ((y - 1) * width + x) * vertexSize;
            v2.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
            
            // Top-right vertex
            vIndex = ((y - 1) * width + (x + 1)) * vertexSize;
            v3.set(vertices[vIndex], vertices[vIndex + 1], vertices[vIndex + 2]);
            
            temp.set(v2).sub(v1).crs(v3.cpy().sub(v1)).nor();
            normal.add(temp);
            count++;
        }
        
        // Average the normals if we have any
        if (count > 0) {
            normal.scl(1.0f / count);
        } else {
            // Fallback to up vector if no triangles were found
            normal.set(0, 1, 0);
        }
        
        return normal.nor(); // Normalize again just to be safe
    }
}