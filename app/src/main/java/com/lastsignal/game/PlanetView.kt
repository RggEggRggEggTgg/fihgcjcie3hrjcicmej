package com.lastsignal.game

import android.content.Context
import android.opengl.GLSurfaceView
import android.opengl.GLES20
import android.opengl.Matrix

class PlanetView(context: Context) : GLSurfaceView(context) {
    private val renderer: PlanetRenderer
    init {
        setEGLContextClientVersion(2)
        renderer = PlanetRenderer()
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }
    fun move(amount: Float) { renderer.move(amount) }
    fun setStage(stage: Int, installed: Int) { renderer.setStage(stage, installed) }
    fun triggerEnding() { renderer.triggerEnding() }
}

private class PlanetRenderer : GLSurfaceView.Renderer {
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val mvp = FloatArray(16)
    private var program = 0
    private var position = 0
    private var color = 0
    private var matrix = 0
    @Volatile private var playerX = 0f
    @Volatile private var stage = 0
    @Volatile private var ending = false
    @Volatile private var installed = 0
    private val vertexShader = """
        uniform mat4 uMVP;
        attribute vec4 aPosition;
        void main(){ gl_Position = uMVP * aPosition; }
    """
    private val fragmentShader = """
        precision mediump float;
        uniform vec4 uColor;
        void main(){ gl_FragColor = uColor; }
    """

    override fun onSurfaceCreated(gl: javax.microedition.khronos.opengles.GL10?, config: javax.microedition.khronos.egl.EGLConfig?) {
        GLES20.glClearColor(0.025f, 0.045f, 0.075f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        program = GLES20.glCreateProgram()
        val vs = shader(GLES20.GL_VERTEX_SHADER, vertexShader)
        val fs = shader(GLES20.GL_FRAGMENT_SHADER, fragmentShader)
        GLES20.glAttachShader(program, vs); GLES20.glAttachShader(program, fs); GLES20.glLinkProgram(program)
        position = GLES20.glGetAttribLocation(program, "aPosition")
        color = GLES20.glGetUniformLocation(program, "uColor")
        matrix = GLES20.glGetUniformLocation(program, "uMVP")
    }
    private fun shader(type: Int, source: String): Int {
        val s = GLES20.glCreateShader(type); GLES20.glShaderSource(s, source); GLES20.glCompileShader(s); return s
    }
    override fun onSurfaceChanged(gl: javax.microedition.khronos.opengles.GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        Matrix.perspectiveM(projection, 0, 58f, width.toFloat() / height.coerceAtLeast(1), 0.1f, 100f)
    }
    fun move(amount: Float) { playerX = (playerX + amount).coerceIn(-4f, 4f) }
    fun setStage(value: Int, done: Int) { stage = value; installed = done }
    fun triggerEnding() { ending = true }

    override fun onDrawFrame(gl: javax.microedition.khronos.opengles.GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)
        Matrix.setLookAtM(view, 0, playerX * 0.18f, 4.2f, 10.5f, 0f, 0.8f, 0f, 0f, 1f, 0f)
        drawCube(0f, -0.45f, 0f, 18f, 0.35f, 18f, floatArrayOf(0.16f,0.13f,0.12f,1f))
        drawCone(-4f, 0f, -3f, 2.5f, 4.5f, floatArrayOf(0.24f,0.13f,0.12f,1f))
        drawCone(4f, 0f, -4f, 2f, 3.4f, floatArrayOf(0.20f,0.12f,0.12f,1f))
        drawCone(0f, 0f, -8f, 3.1f, 5.2f, floatArrayOf(0.28f,0.12f,0.10f,1f))
        drawCube(0f, 0.03f, 0f, 0.22f, 0.06f, 7f, floatArrayOf(0.45f,0.12f,0.06f,1f))
        for (i in 0 until stage.coerceAtMost(12)) {
            val x = -3.6f + (i % 4) * 2.4f
            val z = -1.5f - (i / 4) * 2.0f
            drawCube(x, 0.42f, z, 0.28f, 0.8f, 0.28f, floatArrayOf(0.1f,0.75f,0.95f,1f))
            drawCube(x, 0.9f, z, 0.48f, 0.12f, 0.48f, floatArrayOf(0.4f,0.9f,1f,1f))
        }
        drawCube(playerX, 0.55f, 3.1f, 0.35f, 1.0f, 0.28f, floatArrayOf(0.72f,0.78f,0.82f,1f))
        drawCube(playerX, 1.15f, 3.1f, 0.27f, 0.28f, 0.27f, floatArrayOf(0.1f,0.75f,0.9f,1f))
        if (ending) {
            drawCone(0f, 0f, -8f, 4.5f, 8f, floatArrayOf(0.95f,0.24f,0.035f,1f))
            drawCube(0f, 2.2f, -2f, 7f, 0.25f, 7f, floatArrayOf(0.85f,0.16f,0.025f,1f))
        }
    }

    private fun drawCube(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, c: FloatArray) {
        val v = floatArrayOf(
            -1f,-1f,1f, 1f,-1f,1f, 1f,1f,1f, -1f,-1f,1f, 1f,1f,1f, -1f,1f,1f,
            -1f,-1f,-1f, -1f,1f,-1f, 1f,1f,-1f, -1f,-1f,-1f, 1f,1f,-1f, 1f,-1f,-1f,
            -1f,-1f,-1f, -1f,-1f,1f, -1f,1f,1f, -1f,-1f,-1f, -1f,1f,1f, -1f,1f,-1f,
            1f,-1f,-1f, 1f,1f,-1f, 1f,1f,1f, 1f,-1f,-1f, 1f,1f,1f, 1f,-1f,1f,
            -1f,1f,-1f, -1f,1f,1f, 1f,1f,1f, -1f,1f,-1f, 1f,1f,1f, 1f,1f,-1f,
            -1f,-1f,-1f, 1f,-1f,-1f, 1f,-1f,1f, -1f,-1f,-1f, 1f,-1f,1f, -1f,-1f,1f
        )
        draw(v, x,y,z,sx,sy,sz,c)
    }
    private fun drawCone(x: Float,y: Float,z: Float,r: Float,h: Float,c: FloatArray) {
        val verts = ArrayList<Float>()
        val sides = 24
        for (i in 0 until sides) {
            val a = (i * Math.PI * 2 / sides).toFloat()
            val b = ((i+1) * Math.PI * 2 / sides).toFloat()
            verts.addAll(listOf(0f,h,0f, r*kotlin.math.cos(a),0f,r*kotlin.math.sin(a), r*kotlin.math.cos(b),0f,r*kotlin.math.sin(b)))
            verts.addAll(listOf(0f,0f,0f, r*kotlin.math.cos(b),0f,r*kotlin.math.sin(b), r*kotlin.math.cos(a),0f,r*kotlin.math.sin(a)))
        }
        draw(verts.toFloatArray(),x,y,z,1f,1f,1f,c)
    }
    private fun draw(v: FloatArray,x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,c:FloatArray) {
        val buffer = java.nio.ByteBuffer.allocateDirect(v.size * 4).order(java.nio.ByteOrder.nativeOrder()).asFloatBuffer()
        buffer.put(v).position(0)
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz)
        Matrix.multiplyMM(mvp,0,view,0,model,0); Matrix.multiplyMM(mvp,0,projection,0,mvp,0)
        GLES20.glUniformMatrix4fv(matrix,1,false,mvp,0); GLES20.glUniform4fv(color,1,c,0)
        GLES20.glEnableVertexAttribArray(position)
        GLES20.glVertexAttribPointer(position,3,GLES20.GL_FLOAT,false,0,buffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,v.size/3)
        GLES20.glDisableVertexAttribArray(position)
    }
}
