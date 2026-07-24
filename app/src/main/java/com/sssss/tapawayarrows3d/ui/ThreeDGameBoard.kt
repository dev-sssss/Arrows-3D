package com.sssss.tapawayarrows3d.ui

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sssss.tapawayarrows3d.model.*
import io.github.sceneview.SceneView
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.math.Position
import io.github.sceneview.math.Size
import io.github.sceneview.math.Rotation
import com.google.android.filament.LightManager
import io.github.sceneview.rememberMaterialLoader
import androidx.compose.runtime.remember
import androidx.compose.runtime.key

@Composable
fun ThreeDGameBoard(
    blocks: List<ArrowBlock>,
    onBlockTapped: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val engine = rememberEngine()
    val materialLoader = rememberMaterialLoader(engine)
    
    val blockMaterial = remember(materialLoader) {
        materialLoader.createColorInstance(io.github.sceneview.math.Color(0.2f, 0.5f, 1.0f, 1.0f))
    }
    
    val markerMaterial = remember(materialLoader) {
        materialLoader.createColorInstance(io.github.sceneview.math.Color(1.0f, 1.0f, 1.0f, 1.0f))
    }

    SceneView(
        modifier = modifier,
        engine = engine,
        cameraNode = rememberCameraNode(engine).apply {
            position = Position(x = 6f, y = 6f, z = 10f)
            lookAt(Position(0.5f, 0.5f, 0f))
        },
        onTouchEvent = { _, hitResult ->
            var node = hitResult?.node
            var foundId: String? = null
            Log.d("ArrowEscape", "SceneView onTouchEvent: hit node name = ${node?.name}, parent name = ${node?.parent?.name}")
            while (node != null) {
                if (!node.name.isNullOrEmpty()) {
                    foundId = node.name
                    break
                }
                node = node.parent
            }
            Log.d("ArrowEscape", "Resolved Block ID from touch: $foundId")
            foundId?.let { 
                onBlockTapped(it)
                true
            } ?: false
        }
    ) {
        LightNode(
            type = LightManager.Type.DIRECTIONAL,
            intensity = 60_000f,
            direction = io.github.sceneview.math.Direction(x = -0.5f, y = -1.0f, z = -0.5f),
            color = io.github.sceneview.math.Color(1.0f, 0.95f, 0.8f)
        )

        blocks.forEach { block ->
            key(block.id) {
                CubeNode(
                    size = Size(0.8f),
                    position = Position(block.visualX, block.visualY, block.visualZ),
                    materialInstance = blockMaterial,
                    apply = {
                        name = block.id
                    }
                ) {
                    val offset = 0.41f
                    SphereNode(
                        radius = 0.15f,
                        position = Position(
                            x = block.direction.x * offset,
                            y = block.direction.y * offset,
                            z = block.direction.z * offset
                        ),
                        materialInstance = markerMaterial
                    )
                }
            }
        }
    }
}
