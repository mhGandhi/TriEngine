package com.triengine.projectors;

import com.triengine.vectors.SetVector;
import com.triengine.vectors.Vec;
import com.triengine.projectors.viewstates.ViewState;

public class CameraProjector extends Projector {

    private CameraViewState getCvs(){
        return (CameraViewState)viewState;
    }
    public CameraProjector() {
        super(new CameraViewState());

    }



    @Override
    public int[] project(Vec pSysPos) {
        getCvs().aspectRatio = viewState.screenHeight/(double)viewState.screenWidth;
        double fFovRad = 1.0f / Math.tan(getCvs().fov * 0.5f / 180.0f * 3.14159f);

        double offX,offY,offZ;

        offX = getCvs().offX;
        offY = getCvs().offY;
        offZ = getCvs().offZ;

        double[][] mat =
                {
                        {getCvs().aspectRatio * fFovRad,0,0,0},
                        {0,fFovRad,0,0},
                        {0,0,getCvs().far / (getCvs().far - getCvs().near),1.0d},
                        {offX,offY,(-getCvs().far * getCvs().near) / (getCvs().far - getCvs().near)+offZ,0.0d}
                };


        SetVector v = multiply(pSysPos, mat);
        //System.out.println(v.x+" "+v.y);
        v.x++;v.y++;
        v.x*=0.5*viewState.screenWidth;
        v.y*=0.5*viewState.screenHeight;

        //System.out.println(v.x+" "+v.y);
        return new int[]{(int)Math.round(v.x),(int)Math.round(v.y), (int)Math.round(v.z*1000)};
    }

    SetVector multiply(Vec pV, double[][] pM)
    {
        SetVector o = Vec.o();
        o.x = pV.getX() * pM[0][0] + pV.getY() * pM[1][0] + pV.getZ() * pM[2][0] + pM[3][0];
        o.y = pV.getX() * pM[0][1] + pV.getY() * pM[1][1] + pV.getZ() * pM[2][1] + pM[3][1];
        o.z = pV.getX() * pM[0][2] + pV.getY() * pM[1][2] + pV.getZ() * pM[2][2] + pM[3][2];
        double w = pV.getX() * pM[0][3] + pV.getY() * pM[1][3] + pV.getZ() * pM[2][3] + pM[3][3];

        if (w != 0)
        {
            o.x /= w; o.y /= w; o.z /= w;
        }

        return o;
    }

    public static SetVector multiplyMatrixVector(double[][] matrix, Vec pV) {
        double[] result = new double[4];
        double[] vector = {pV.getX(),pV.getY(),pV.getZ(),1};
        for (int i = 0; i < 4; i++) {  // Row loop
            result[i] = 0;
            for (int j = 0; j < 4; j++) {  // Column loop
                result[i] += matrix[i][j] * vector[j];
            }
        }
        return Vec.v(result[0],result[1],result[2]);
    }


    public static class CameraViewState extends ViewState{
        public double offX = 0;
        public double offY = 0;
        public double offZ = 0;
        public double scale = 1;
        double aspectRatio;
        double fov = 90;
        double near = 0.5;
        double far = 1000;
        double rotX = 0;
        double rotY=0;
        public double rotZ=0;

        public void setRotX(double rotX) {
            this.rotX = rotX%360;
        }
        public void setRotY(double rotY) {
            this.rotY = rotY%360;
        }
        public void setRotZ(double rotZ) {
            this.rotZ = rotZ%360;
        }
    }
}
