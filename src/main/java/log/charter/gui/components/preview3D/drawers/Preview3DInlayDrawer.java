package log.charter.gui.components.preview3D.drawers;

import static log.charter.gui.components.preview3D.Preview3DUtils.bottomStringPosition;
import static log.charter.gui.components.preview3D.Preview3DUtils.getFretPosition;
import static log.charter.gui.components.preview3D.Preview3DUtils.stringDistance;

import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

import log.charter.data.ChartData;
import log.charter.data.config.values.InstrumentConfig;
import log.charter.gui.components.preview3D.glUtils.Matrix4;
import log.charter.gui.components.preview3D.glUtils.TexturesHolder;
import log.charter.gui.components.preview3D.shaders.ShadersHolder;
import log.charter.gui.components.preview3D.shaders.ShadersHolder.BaseTextureShaderDrawData;
import log.charter.util.data.DoubleRange;

public class Preview3DInlayDrawer {
	private ChartData chartData;
	private TexturesHolder texturesHolder;

	public void init(final ChartData chartData, final TexturesHolder texturesHolder) {
		this.chartData = chartData;
		this.texturesHolder = texturesHolder;
	}

	public void draw(final ShadersHolder shadersHolder) {
		final BaseTextureShaderDrawData drawData = shadersHolder.new BaseTextureShaderDrawData();

		final double y0 = bottomStringPosition - stringDistance / 2;
		final double y1 = bottomStringPosition
				+ stringDistance * (chartData.strings() - 0.5);

		for (int i = 0; i <= InstrumentConfig.frets && i < 32; i++) {
			final DoubleRange x = new DoubleRange(getFretPosition(i), getFretPosition(i + 1));
			final double tx0 = (i % 8) / 8.0;
			final double tx1 = tx0 + 0.125;
			final double ty0 = (i / 8) / 4.0;
			final double ty1 = ty0 + 0.25;

			drawData.addZQuad(x.min, x.max, y0, y1, -0.01, tx0, tx1, ty0, ty1);
		}

		GL30.glDisable(GL30.GL_DEPTH_TEST);
		drawData.draw(GL33.GL_QUADS, Matrix4.identity, texturesHolder.getTextureId("inlay"));
		GL30.glEnable(GL30.GL_DEPTH_TEST);
	}
}
