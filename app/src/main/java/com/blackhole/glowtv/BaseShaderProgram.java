package com.blackhole.glowtv;

import android.content.Context;
import android.opengl.GLES20;

/**
 * Base para todos los programas GLSL:
 *  - Compila y linka shaders desde assets.
 *  - Cachea ubicaciones de uniforms: u_Time, u_MVP, u_Resolution.
 */
public abstract class BaseShaderProgram {
    protected final int programId;
    private final int uTimeLoc;
    private final int uMvpLoc;
    private final int uResolutionLoc;

    public BaseShaderProgram(Context ctx,
                             String vertexAssetPath,
                             String fragmentAssetPath) {
        programId = ShaderUtils.createProgramFromAssets(
                ctx, vertexAssetPath, fragmentAssetPath);
        uTimeLoc       = GLES20.glGetUniformLocation(programId, "u_Time");
        uMvpLoc        = GLES20.glGetUniformLocation(programId, "u_MVP");
        uResolutionLoc = GLES20.glGetUniformLocation(programId, "u_Resolution");
    }

    public void useProgram() {
        GLES20.glUseProgram(programId);
    }

    public void setTime(float phase) {
        GLES20.glUniform1f(uTimeLoc, phase);
    }

    public void setMvpAndResolution(float[] mvpMatrix, int width, int height) {
        GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0);
        GLES20.glUniform2f(uResolutionLoc, (float)width, (float)height);
    }
}
