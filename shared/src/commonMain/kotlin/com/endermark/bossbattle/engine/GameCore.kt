package com.endermark.bossbattle.engine

import com.endermark.bossbattle.model.BossLevel
import com.endermark.bossbattle.model.FrameInput
import com.endermark.bossbattle.model.GameState
import com.endermark.bossbattle.model.LevelCatalog
import com.endermark.bossbattle.model.StepResult

/**
 * Pure, stateless Functional Core entry point.
 *
 * All simulation state (including timers, indices, and input latches) lives inside [GameState].
 * Imperative shells (Android [GameSurfaceView], Web [Main]) can either call [GameCore.step]
 * directly or use the thin [BossBattleEngine] shell wrapper.
 */
object GameCore {

    fun initialState(
        level: BossLevel = LevelCatalog.LEVEL_1,
        worldWidth: Float = BossBattleEngine.DEFAULT_WORLD_WIDTH,
        worldHeight: Float = BossBattleEngine.DEFAULT_WORLD_HEIGHT
    ): GameState {
        return BossBattleEngine(level = level, worldWidth = worldWidth, worldHeight = worldHeight).state
    }

    fun start(state: GameState): GameState {
        val runner = BossBattleEngine(
            level = state.level,
            worldWidth = state.worldWidth,
            worldHeight = state.worldHeight,
            initialState = state
        )
        runner.startGame()
        return runner.state
    }

    fun step(state: GameState, input: FrameInput, dtSeconds: Float): StepResult {
        val runner = BossBattleEngine(
            level = state.level,
            worldWidth = state.worldWidth,
            worldHeight = state.worldHeight,
            initialState = state
        )
        if (input.tapOrRestart) {
            runner.handleTapOrRestart()
        }
        input.targetPlayerX?.let { runner.setPlayerTargetX(it) }
        input.moveInput?.let { runner.setMoveInput(it) }
        if (input.joystickX != null || input.joystickY != null) {
            runner.setJoystickInput(input.joystickX ?: state.joystickX, input.joystickY ?: state.joystickY)
        }
        input.firing?.let { runner.setFiring(it) }
        input.blocking?.let { runner.setBlocking(it) }
        if (input.jumpPressed) {
            runner.triggerJump()
        }
        if (input.attackPressed) {
            runner.triggerMeleeAttack()
        }
        if (input.specialPressed) {
            runner.triggerSpecialAttack()
        }
        runner.update(dtSeconds)
        return StepResult(
            state = runner.state,
            soundEvents = runner.drainSoundEvents()
        )
    }
}
