#ifdef GL_ES
precision mediump float;
#endif

// Vertex Shader para Fondo con Textura + Estrellas
// Renderiza el fondo INFINITAMENTE LEJOS (en el far plane)

attribute vec2 a_Position;
attribute vec2 a_TexCoord;

varying vec2 v_TexCoord;

void main() {
    v_TexCoord = a_TexCoord;
    // Renderizar en Z = 0.9999 (casi en el far plane)
    gl_Position = vec4(a_Position, 0.9999, 1.0);
}
