ServerRPC = {}
ClientRPC = {}
MulticastRPC = {}
LuaEventContainer = {}
Reliable = true
ServerRPC.ServerRPC_NearDeathGiveupRescue, ({}).Params = {}, {}
Reliable = true
ServerRPC.ServerRPC_CarryDeadBox, ({}).Params, ({})[1] = {}, {}, UEnums.EPropertyClass.Object
Reliable = true
ServerRPC.RPC_Server_GmPlayAction, ({}).Params, ({})[1] = {}, {}, UEnums.EPropertyClass.Int
Reliable = true
MulticastRPC.MulticastRPC_GmPlayAction, ({}).Params, ({})[1] = {}, {}, UEnums.EPropertyClass.Int
Reliable = true
ClientRPC.RPC_Client_SetShouldCheckPassWall, ({}).Params, ({})[1] = {}, {}, UEnums.EPropertyClass.Bool
local L1_1 = import("ENetRole")
local L2_2 = import("EPawnState")
local L3_3 = import("ESpecialMovementType")
local L4_4 = import("ESpiderSwingMoveState")
local L5_5 = import("ESurviveWeaponPropSlot")
local L6_6 = import("EParachuteState")
local L7_7 = import("EMovementMode")
local L8_8 = import("EStateType")
local L9_9 = import("ESTEPoseState")
local L10_10 = import("EGameModeType")
local L11_11 = import("STExtraGameStateBase")
local L12_12 = import("KismetSystemLibrary")
local L13_13 = import("STExtraBlueprintFunctionLibrary")
local L14_14 = require("GameLua.GameCore.Data.GameplayData")
local L15_15 = require("GameLua.Mod.BaseMod.Common.GamePlayTools")
local L16_16 = require("GameLua.Mod.BaseMod.GamePlay.Config.MatchModeIdsConfig")
local L17_17 = {}
Attr = "WalkSpeed"
Boost = 160.0
L17_17.Sprint, ({}).Orig = {}, 160.5
Attr = "WalkSpeed"
Boost = 160.0
L17_17.CrouchSprint, ({}).Orig = {}, 6.5
Attr = "EnergySpeedScale"
Boost = 160.0
L17_17.EnergyPhase3, ({}).Orig = {}, 1.024999976158142
Attr = "EnergySpeedScale"
Boost = 160.0
L17_17.EnergyPhase4, ({}).Orig = {}, 1.062000036239624
Attr = "WalkSpeed"
Boost = 160.0
L17_17.Crouch, ({}).Orig = {}, -135.25
Attr = "WalkSpeed"
Boost = 160.0
L17_17.Prone, ({}).Orig = {}, -359.5
Attr = "WalkSpeed"
Boost = 160.0
L17_17.Crawl, ({}).Orig = {}, -359.5
Attr = "WalkSpeed"
Boost = 160.0
L17_17.MoveBack_Stand, ({}).Orig = {}, -143.89999389648438
Attr = "WalkSpeed"
Boost = 160.0
L17_17.MoveRight_Stand, ({}).Orig = {}, -119.9000015258789
Attr = "WalkSpeed"
Boost = 160.0
L17_17.MoveBack_Crouch, ({}).Orig = {}, -103.27999877929688
Attr = "WalkSpeed"
Boost = 160.0
L17_17.MoveRight_Crouch, ({}).Orig = {}, -86.05000305175781
Attr = "WalkSpeed"
Boost = 160.0
L17_17.MoveBack_Prone, ({}).Orig = {}, -20
Attr = "WalkSpeed"
Boost = 160.0
L17_17.MoveRight_Prone, ({}).Orig = {}, -20
Attr = "SpeedScale"
Boost = 160.0
L17_17.SetWalkSpeedForNearDeath, ({}).Orig = {}, -0.6399999856948853
Attr = "SpeedScale"
Boost = 160.0
L17_17.MoveRight_Prone_Shoulder, ({}).Orig = {}, 0.8999999761581421
Attr = "SpeedScale"
Boost = 160.0
L17_17.MoveForward_Prone_Shoulder, ({}).Orig = {}, 0.8999999761581421
Attr = "SpeedScale"
Boost = 160.0
L17_17.MoveBack_Prone_Shoulder, ({}).Orig = {}, 0.8999999761581421
Attr = "SpeedScale"
Boost = 160.0
L17_17.MoveRight_Stand_CarryBack, ({}).Orig = {}, 0.75
Attr = "SpeedScale"
Boost = 160.0
L17_17.MoveForward_Stand_CarryBack, ({}).Orig = {}, 0.75
Attr = "SpeedScale"
Boost = 160.0
L17_17.MoveBack_Stand_CarryBack, ({}).Orig = {}, 0.75
local L18_18 = 650.0
local L19_19 = 350.0
if slua_GameFrontendHUD then
end
if _G._MOD_LOADED and _G._MOD_PC == slua_GameFrontendHUD:GetPlayerController() then
  return
end
_G._MOD_LOADED = true
_G._MOD_PC = slua_GameFrontendHUD:GetPlayerController()
_G._MENU_monitorWorld = _G._MENU_monitorWorld
if not _G._MENU_wasInMatch then
end
_G._MENU_wasInMatch = false
if not _G._MENU_nilStreak then
end
_G._MENU_nilStreak = 0
_G._MENU_lastPlayerObj = _G._MENU_lastPlayerObj
if not _G._MENU_tickCount then
end
_G._MENU_tickCount = 0
if not _G.CodexConfig then
  EspLine = false
  EspBox = false
  WallHack = false
  NameEsp = false
  DistanceEsp = false
  EspSkeletal = false
  EspHealth = false
  Fps165 = false
  Aimbot = false
  MagicBullet = false
  BulletTrack = false
  Headshot = false
  NoRecoil = false
  LessRecoil = false
  Crosshair = false
  SmallScope = false
  NoGrass = false
  IpadView = false
  FastLanding = false
  VehiclesFlying = false
  CharacterSpeed = false
  EnemyCounter = false
  BigHead1 = false
  BigHead2 = false
  BigHead3 = false
  BigHead4 = false
  BigHead5 = false
  ThemeColor = 3
  MagicBulletValue = 110
  AimbotValue = 1.0
  AimbotFOV = 1.0
  AimbotRange = 1.0
  AimbotSmooth = 1.0
  AimbotDelay = 1.0
  AimbotRecoil = 1.0
  AimbotBone = 1.0
end
_G.CodexConfig = {}

local L29_29 = "Fps165"
local L30_30 = "Aimbot"
local L31_31 = "MagicBullet"
local L32_32 = "BulletTrack"
local L33_33 = "Headshot"
local L34_34 = "NoRecoil"
L20_20[1] = "EspLine"
L20_20[2] = "EspBox"
L20_20[3] = "WallHack"
L20_20[4] = "NameEsp"
L20_20[5] = "DistanceEsp"
L20_20[6] = "EspSkeletal"
L20_20[7] = "EspHealth"
L20_20[8] = "EnemyCounter"
L20_20[9] = L29_29
L20_20[10] = L30_30
L20_20[11] = L31_31
L20_20[12] = L32_32
L20_20[13] = L33_33
L20_20[14] = L34_34
L20_20[15] = "LessRecoil"
L20_20[16] = "Crosshair"
L20_20[17] = "SmallScope"
L20_20[18] = "NoGrass"
L20_20[19] = "IpadView"
L20_20[20] = "FastLanding"
L20_20[21] = "VehiclesFlying"
L20_20[22] = "CharacterSpeed"
L20_20[23] = "BigHead1"
L20_20[24] = "BigHead2"
L20_20[25] = "BigHead3"
L20_20[26] = "BigHead4"
L20_20[27] = "BigHead5"

L21_21[1] = "AimbotValue"
L21_21[2] = L23_23
L21_21[3] = L24_24
L21_21[4] = L25_25
L21_21[5] = L26_26
L21_21[6] = L27_27
local L21_21[7] = "AimbotBone"
local ({}).EspLine = "Draw Lines"
L22_22.EspBox = "Draw Box"
L22_22.WallHack = "Wall Hack"
L22_22.NameEsp = "Player Name"
L22_22.DistanceEsp = "ESP Distance"
L22_22.EspSkeletal = "Skeleton Esp"
L22_22.EspHealth = "ESP Health"
L22_22.EnemyCounter = "Enemy Counter"
L22_22.Aimbot = "Aimbot"
L22_22.MagicBullet = "Magic Bullet"
L22_22.BulletTrack = "Bullet Track"
L22_22.Headshot = "Auto Headshot"
L22_22.NoRecoil = "No Recoil"
L22_22.Crosshair = "Crosshair"
L22_22.SmallScope = "Small Scope"
L22_22.Fps165 = "165 FPS"
L22_22.NoGrass = "No Grass"
L22_22.IpadView = "iPad View"
L22_22.FastLanding = "Fast Landing"
L22_22.VehiclesFlying = "Fly Vehicles"
L22_22.CharacterSpeed = "Speed Hack"
L23_23 = require
L24_24 = import
L25_25 = pcall
L26_26 = ipairs
L27_27 = pairs
L28_28 = tostring
L29_29 = math
L30_30 = string

function L31_31(A0_62)
  if type(A0_62) ~= "number" then
    return "1.0"
  end
  return L30_30.format("%.1f", A0_62)
end

L32_32 = nil
L33_33 = nil
L34_34 = nil
if _G._MENU_wasInMatch then
  L25_25(function()
    L0_63, _FOR_, L2_65 = L26_26(L21_21)
    for L3_66, L4_67 in L0_63, _FOR_, L2_65 do
      _G.CodexConfig[L4_67] = 1.0
      
    end
    L0_63 = print
    L0_63("[MENU] CATCH-UP RESET ON LOAD")
    
  end)
end
if not L24_24("SlateColor") then
end
;({})[1] = L24_24("LinearColor")(1.0, 0.0, 0.0, 1)
;({})[2] = L24_24("LinearColor")(1.0, 0.5, 0.0, 1)
;({})[3] = L24_24("LinearColor")(1.0, 1.0, 0.0, 1)
;({})[4] = L24_24("LinearColor")(0.5, 1.0, 0.0, 1)
;({})[5] = L24_24("LinearColor")(0.0, 1.0, 0.0, 1)
;({})[6] = L24_24("LinearColor")(0.0, 1.0, 1.0, 1)
;({})[7] = L24_24("LinearColor")(0.0, 0.5, 1.0, 1)
;({})[8] = L24_24("LinearColor")(0.5, 0.0, 1.0, 1)
;({})[9] = L24_24("LinearColor")(1.0, 0.0, 1.0, 1)
;({})[10] = L24_24("LinearColor")(1.0, 0.0, 0.5, 1)
;({})[11] = L24_24("LinearColor")(1.0, 1.0, 1.0, 1)
;({})[12] = L24_24("LinearColor")(0.8, 0.8, 0.8, 1)
;({})[13] = L24_24("LinearColor")(0.8, 0.8, 0.8, 1)
;({})[14] = L24_24("LinearColor")(0.8, 0.8, 0.8, 1)
;({})[15] = L24_24("LinearColor")(0.8, 0.8, 0.8, 1)
;({})[16] = L24_24("LinearColor")(0.8, 0.8, 0.8, 1)
;({})[17] = L24_24("LinearColor")(0.8, 0.8, 0.8, 1)
;({})[18] = L24_24("LinearColor")(0.8, 0.8, 0.8, 1)
;({})[19] = L24_24("LinearColor")(0.8, 0.8, 0.8, 1)
;({})[20] = L24_24("LinearColor")(0.8, 0.8, 0.8, 1)
;({})[21] = L24_24("LinearColor")(0.8, 0.8, 0.8, 1)
;({})[22] = L24_24("LinearColor")(0.8, 0.8, 0.8, 1)
;({})[23] = L24_24("LinearColor")(0.8, 0.8, 0.8, 1)
bg_main = L24_24("LinearColor")(0.0, 0.0, 0.0, 0.01)
bg_sidebar = L24_24("LinearColor")(0.0, 0.0, 0.0, 0.15)
bg_row = L24_24("LinearColor")(1.0, 1.0, 1.0, 0.0)
text_white = L24_24("LinearColor")(1.0, 1.0, 1.0, 1.0)
text_grey = L24_24("LinearColor")(0.85, 0.85, 0.85, 1.0)
text_dark = L24_24("LinearColor")(0.05, 0.05, 0.05, 1.0)
if not _G.CodexConfig.ThemeColor then
end
accent = ({})[3]
toggle_off = L24_24("LinearColor")(0.2, 0.2, 0.2, 0.8)
knob_white = L24_24("LinearColor")(1.0, 1.0, 1.0, 1.0)
transparent = L24_24("LinearColor")(0, 0, 0, 0.01)

function L53_53(A0_90, A1_91, A2_92, A3_93, A4_94, A5_95, A6_96)
  local L7_97
  L25_25(function()
    L7_97 = CGame:NewObjectFromPath("/Script/UMG.Border", A0_90)
    if L7_97 and _UPVALUE3_(L7_97) then
      L7_97:SetBrushColor(A5_95)
      L7_97:SetWidgetVisibility(UEnums.ESlateVisibility.SelfHitTestInvisible)
      local L0_98 = A0_90:AddChildToCanvas(L7_97)
      if L0_98 then
        L0_98:SetAutoSize(false)
        L0_98:SetPosition(_UPVALUE5_(A1_91, A2_92))
        L0_98:SetSize(_UPVALUE5_(A3_93, A4_94))
        
        if not A6_96 then
        end
        L1_99(L2_100, 0)
      end
    end
  end)
  return L7_97
end

function L54_54(A0_101, A1_102, A2_103, A3_104, A4_105, A5_106, A6_107)
  local L7_108 = 2
  L53_53(A0_101, A1_102, A2_103, A3_104, L7_108, A5_106, A6_107)
  L53_53(A0_101, A1_102, A2_103 + A4_105 - L7_108, A3_104, L7_108, A5_106, A6_107)
  L53_53(A0_101, A1_102, A2_103, L7_108, A4_105, A5_106, A6_107)
  L53_53(A0_101, A1_102 + A3_104 - L7_108, A2_103, L7_108, A4_105, A5_106, A6_107)
end

function L55_55(A0_109, A1_110, A2_111, A3_112, A4_113, A5_114, A6_115)
  local L7_116 = _UPVALUE0_(A5_114.R, A5_114.G, A5_114.B, 0.3)
  local L8_117 = 2
  L53_53(A0_109, A1_110 - 1, A2_111 - 1, A3_112 + 2, L8_117 + 1, L7_116, A6_115 - 1)
  L53_53(A0_109, A1_110 - 1, A2_111 + A4_113 - L8_117, A3_112 + 2, L8_117 + 1, L7_116, A6_115 - 1)
  L53_53(A0_109, A1_110 - 1, A2_111, L8_117 + 1, A4_113, L7_116, A6_115 - 1)
  L53_53(A0_109, A1_110 + A3_112 - L8_117, A2_111, L8_117 + 1, A4_113, L7_116, A6_115 - 1)
  L54_54(A0_109, A1_110, A2_111, A3_112, A4_113, A5_114, A6_115)
end

function L56_56(A0_118, A1_119, A2_120, A3_121, A4_122, A5_123, A6_124, A7_125, A8_126)
  local L9_127
  L25_25(function()
    L9_127 = CGame:NewObjectFromPath("/Script/UMG.TextBlock", A0_118)
    if L9_127 and _UPVALUE3_(L9_127) then
      L9_127:SetText(A1_119)
      if _UPVALUE5_ then
        L9_127:SetColorAndOpacity(_UPVALUE5_(A5_123))
      else
        L9_127:SetColorAndOpacity(A5_123)
      end
      if L9_127.Font then
        L9_127.Font, L9_127.Font.Size = L9_127.Font, A4_122
      end
      L9_127:SetWidgetVisibility(UEnums.ESlateVisibility.SelfHitTestInvisible)
      local L0_128 = A0_118:AddChildToCanvas(L9_127)
      if L0_128 then
        L0_128:SetAutoSize(true)
        if not A7_125 then
        end
        if not A8_126 then
        end
        L0_128:SetAlignment(_UPVALUE8_(0.5, 0.5))
        L0_128:SetPosition(_UPVALUE8_(A2_120, A3_121))
        
        if not A6_124 then
        end
        L1_129(L2_130, 100)
      end
    end
  end)
  return L9_127
end

function L57_57(A0_131, A1_132, A2_133, A3_134, A4_135, A5_136)
  if not _G.CodexConfig[A5_136] then
    local L6_137 = false
  end
  L55_55(A0_131, A2_133, A3_134, A4_135, _UPVALUE2_, _UPVALUE3_.accent, 201)
  L56_56(A0_131, A1_132, A2_133 + 15, A3_134 + _UPVALUE2_ / 2, 16, _UPVALUE3_.text_white, 300, 0, 0.5)
  local L7_138 = 50
  local L8_139 = 26
  local L9_140 = A2_133 + A4_135 - L7_138 - 15
  local L10_141 = A3_134 + (_UPVALUE2_ - L8_139) / 2
  if not L6_137 or not _UPVALUE5_(_UPVALUE3_.accent.R, _UPVALUE3_.accent.G, _UPVALUE3_.accent.B, 0.3) then
    local L11_142 = _UPVALUE5_(0.0, 0.0, 0.0, 0.2)
  end
  L53_53(A0_131, L9_140, L10_141, L7_138, L8_139, L11_142, 249)
  if not L6_137 or not _UPVALUE3_.accent then
  end
  L55_55(A0_131, L9_140, L10_141, L7_138, L8_139, _UPVALUE3_.text_grey, 250)
  local L12_143 = L8_139 - 4
  if not L6_137 or not (L9_140 + L7_138 - L12_143 - 2) then
    local L13_144 = L9_140 + 2
  end
  L53_53(A0_131, L13_144, L10_141 + 2, L12_143, L12_143, _UPVALUE3_.knob_white, 251)
  if not L6_137 or not "ON" then
  end
  if not L6_137 or not (L9_140 + 12) then
  end
  L56_56(A0_131, "OFF", L9_140 + L7_138 - 12, L10_141 + L8_139 / 2, 10, _UPVALUE3_.text_white, 252, 0.5, 0.5)
  local L14_145 = _UPVALUE7_
  local L15_146 = A0_131
  local L16_147 = A2_133
  local L17_148 = A3_134
  local L18_149 = A4_135
  L14_145(L15_146, L16_147, L17_148, L18_149, _UPVALUE2_, 900, function()
    local _G.CodexConfig[A5_136] = not _G.CodexConfig[A5_136] and true
    if A5_136 == "CharacterSpeed" then
      function L1_151()
        if slua_GameFrontendHUD then
          local L0_153 = slua_GameFrontendHUD:GetPlayerController()
        end
        if L0_153 then
          local L1_154 = L0_153:GetPlayerSafety()
          if L1_154 and L1_154.ApplySpeedHack then
            L1_154:ApplySpeedHack()
          end
        end
      end
      
      L25_25(L1_151)
    end
    local L0_150 = L32_32
    L0_150()
  end)
end

function L58_58(A0_155, A1_156, A2_157, A3_158, A4_159, A5_160, A6_161, A7_162)
  L55_55(A0_155, A2_157, A3_158, A4_159, _UPVALUE1_, _UPVALUE2_.accent, 201)
  L56_56(A0_155, A1_156, A2_157 + 15, A3_158 + _UPVALUE1_ / 2, 16, _UPVALUE2_.text_white, 300, 0, 0.5)
  local L8_163 = 50
  local L9_164 = 34
  local L10_165 = 65
  local L11_166 = 6
  local L12_167 = L8_163 + L11_166 + L10_165 + L11_166 + L8_163
  local L13_168 = A2_157 + A4_159 - L12_167 - 15
  local L14_169 = A3_158 + (_UPVALUE1_ - L9_164) / 2
  local L15_170 = L13_168
  local L16_171 = L15_170 + L8_163 + L11_166
  local L17_172 = L16_171 + L10_165 + L11_166
  L53_53(A0_155, L15_170, L14_169, L8_163, L9_164, _UPVALUE2_.bg_sidebar, 250)
  L55_55(A0_155, L15_170, L14_169, L8_163, L9_164, _UPVALUE2_.accent, 251)
  L56_56(A0_155, "PREV", L15_170 + L8_163 / 2, L14_169 + L9_164 / 2, 11, _UPVALUE2_.text_white, 252, 0.5, 0.5)
  _UPVALUE5_(A0_155, L15_170, L14_169, L8_163, L9_164, 900, function()
    local L0_180 = A6_161()
    _FOR_, L3_183, L4_184 = L26_26(A5_160)
    for L5_185, L6_186 in _FOR_, L3_183, L4_184 do
      local L7_187 = L29_29.abs(L6_186 - L0_180)
      if L7_187 < 0.01 then
        break
      end
    end
    if L5_185 - 1 < 1 then
      local L1_181 = #A5_160
    end
    L3_183 = A5_160[L1_181]
    A7_162(L3_183)
    local L2_182 = L32_32
    L2_182()
  end)
  L53_53(A0_155, L16_171, L14_169, L10_165, L9_164, _UPVALUE2_.bg_sidebar, 250)
  L55_55(A0_155, L16_171, L14_169, L10_165, L9_164, _UPVALUE2_.accent, 251)
  L56_56(A0_155, L31_31(A6_161()), L16_171 + L10_165 / 2, L14_169 + L9_164 / 2, 16, _UPVALUE2_.accent, 252, 0.5, 0.5)
  L53_53(A0_155, L17_172, L14_169, L8_163, L9_164, _UPVALUE2_.bg_sidebar, 250)
  L55_55(A0_155, L17_172, L14_169, L8_163, L9_164, _UPVALUE2_.accent, 251)
  L56_56(A0_155, "NEXT", L17_172 + L8_163 / 2, L14_169 + L9_164 / 2, 11, _UPVALUE2_.text_white, 252, 0.5, 0.5)
  local L18_173 = _UPVALUE5_
  local L19_174 = A0_155
  local L20_175 = L17_172
  local L21_176 = L14_169
  local L22_177 = L8_163
  local L23_178 = L9_164
  local L24_179 = 900
  L18_173(L19_174, L20_175, L21_176, L22_177, L23_178, L24_179, function()
    local L0_188 = A6_161()
    _FOR_, L3_191, L4_192 = L26_26(A5_160)
    for L5_193, L6_194 in _FOR_, L3_191, L4_192 do
      local L7_195 = L29_29.abs(L6_194 - L0_188)
      if L7_195 < 0.01 then
        break
      end
    end
    if L5_193 + 1 > #A5_160 then
      local L1_189 = 1
    end
    L3_191 = A5_160[L1_189]
    A7_162(L3_191)
    local L2_190 = L32_32
    L2_190()
  end)
end

function L59_59(A0_196, A1_197, A2_198, A3_199)
  
  if not L4_200 or not _UPVALUE3_.accent then
  end
  L53_53(A0_196, 0, A2_198, _UPVALUE2_, 45, _UPVALUE3_.bg_sidebar, 200)
  if L4_200 then
    L55_55(A0_196, 0, A2_198, _UPVALUE2_, 45, _UPVALUE3_.accent, 201)
  else
    L54_54(A0_196, 0, A2_198, _UPVALUE2_, 45, _UPVALUE3_.accent, 201)
  end
  if not L4_200 or not _UPVALUE3_.text_dark then
  end
  L56_56(A0_196, A1_197, _UPVALUE2_ / 2, A2_198 + 22, 16, _UPVALUE3_.text_grey, 300)
  _UPVALUE7_(A0_196, 0, A2_198, _UPVALUE2_, 45, 900, function()
    _UPVALUE0_ = A3_199
    L32_32()
  end)
end

function L32_32()
  if _UPVALUE0_ and _UPVALUE1_(_UPVALUE0_) then
    L25_25(function()
      _UPVALUE0_:RemoveFromParent()
    end)
    _UPVALUE0_ = nil
  end
  local L0_201 = _UPVALUE3_()
  if not L0_201 then
    return
  end
  if not _G.CodexConfig.ThemeColor then
  end
  _UPVALUE4_.accent = _UPVALUE5_[3]
  if _UPVALUE7_ and _UPVALUE7_.text and _UPVALUE1_(_UPVALUE7_.text) then
    L25_25(function()
      if _UPVALUE0_ then
        local L2_226 = _UPVALUE0_
        L2_226 = L2_226(_UPVALUE2_.accent)
        _UPVALUE1_.text:SetColorAndOpacity(L2_226, L2_226(_UPVALUE2_.accent))
        break 
      end
      local L0_224 = _UPVALUE1_.text.SetColorAndOpacity
      local L2_226 = _UPVALUE2_.accent
      repeat
        L0_224(L1_225, L2_226)
      until true
    end)
  end
  if _UPVALUE9_ == 2 then
  elseif _UPVALUE9_ == 3 then
  elseif _UPVALUE9_ == 4 then
  elseif _UPVALUE9_ == 5 then
  end
  
  L25_25(function()
    _UPVALUE0_ = CGame:NewObjectFromPath("/Script/UMG.CanvasPanel", L0_201)
    if _UPVALUE0_ and _UPVALUE3_(_UPVALUE0_) then
      local L0_227 = L0_201:AddChildToCanvas(_UPVALUE0_)
      if L0_227 then
        L0_227:SetAutoSize(false)
        L0_227:SetZOrder(10000)
        if _UPVALUE4_ then
          L0_227:SetAnchors(_UPVALUE4_(0, 0, 0, 0))
        end
        L0_227:SetAlignment(_UPVALUE5_(0, 0))
        
        L1_228(L2_229, _UPVALUE5_(30, 80))
        L2_229 = L0_227
        L1_228 = L0_227.SetSize
        L1_228(L2_229, _UPVALUE5_(_UPVALUE6_, L1_202))
      end
    end
  end)
  if not _UPVALUE0_ or not _UPVALUE1_(_UPVALUE0_) then
    return
  end
  L55_55(_UPVALUE0_, 0, 0, _UPVALUE12_, L1_202, _UPVALUE4_.accent, 2)
  L55_55(_UPVALUE0_, 2, 2, _UPVALUE12_ - 4, _UPVALUE14_ - 4, _UPVALUE4_.accent, 3)
  L56_56(_UPVALUE0_, "CODEXMASTER VIP", _UPVALUE12_ / 2, _UPVALUE14_ / 2, 20, _UPVALUE4_.accent, 100)
  L53_53(_UPVALUE0_, _UPVALUE12_ - 45, 10, 32, 30, _UPVALUE4_.accent, 200)
  L55_55(_UPVALUE0_, _UPVALUE12_ - 45, 10, 32, 30, _UPVALUE4_.text_white, 201)
  L56_56(_UPVALUE0_, "X", _UPVALUE12_ - 29, 25, 16, _UPVALUE4_.text_white, 300)
  _UPVALUE17_(_UPVALUE0_, _UPVALUE12_ - 45, 10, 32, 30, 900, function()
    _UPVALUE0_ = false
    L25_25(function()
      L1_231 = _UPVALUE0_
      local L0_230 = _UPVALUE0_.SetWidgetVisibility
      local L2_232 = UEnums.ESlateVisibility.Collapsed
      L0_230(L1_231, L2_232)
    end)
  end)
  local L2_203 = _UPVALUE14_ + 15
  L59_59(_UPVALUE0_, "ESP", L2_203, 1)
  L59_59(_UPVALUE0_, "AIMBOT", L2_203 + 53, 2)
  L59_59(_UPVALUE0_, "HEADSHOT", L2_203 + 106, 3)
  L59_59(_UPVALUE0_, "MISC", L2_203 + 159, 4)
  L59_59(_UPVALUE0_, "THEME", L2_203 + 212, 5)
  local L3_204 = _UPVALUE20_ + 20
  local L4_205 = _UPVALUE14_ + 15
  local L5_206 = _UPVALUE12_ - _UPVALUE20_ - 35
  local L6_207 = L29_29.floor((L5_206 - 15) / 2)
  local L7_208 = L3_204
  local L8_209 = L3_204 + L6_207 + 15
  local L9_210 = _UPVALUE22_ + 8
  if _UPVALUE9_ == 1 then
    L57_57(_UPVALUE0_, L22_22.EspLine, L7_208, L4_205, L6_207, "EspLine")
    L57_57(_UPVALUE0_, L22_22.EspBox, L8_209, L4_205, L6_207, "EspBox")
    L57_57(_UPVALUE0_, L22_22.WallHack, L7_208, L4_205 + L9_210, L6_207, "WallHack")
    L57_57(_UPVALUE0_, L22_22.NameEsp, L8_209, L4_205 + L9_210, L6_207, "NameEsp")
    L57_57(_UPVALUE0_, L22_22.DistanceEsp, L7_208, L4_205 + L9_210 * 2, L6_207, "DistanceEsp")
    L57_57(_UPVALUE0_, L22_22.EspSkeletal, L8_209, L4_205 + L9_210 * 2, L6_207, "EspSkeletal")
    L57_57(_UPVALUE0_, L22_22.EspHealth, L7_208, L4_205 + L9_210 * 3, L6_207, "EspHealth")
    L57_57(_UPVALUE0_, L22_22.EnemyCounter, L8_209, L4_205 + L9_210 * 3, L6_207, "EnemyCounter")
  else
    if _UPVALUE9_ == 2 then
      L57_57(_UPVALUE0_, L22_22.Aimbot, L7_208, L4_205 + 0 * L9_210, L6_207, "Aimbot")
      L57_57(_UPVALUE0_, L22_22.MagicBullet, L7_208, L4_205 + 1 * L9_210, L6_207, "MagicBullet")
      L57_57(_UPVALUE0_, L22_22.BulletTrack, L7_208, L4_205 + 2 * L9_210, L6_207, "BulletTrack")
      ;({})[1] = 1.0
      ;({})[2] = 2.0
      ;({})[3] = 3.0
      ;({})[4] = 4.0
      ;({})[5] = 5.0
      ;({})[6] = 6.0
      ;({})[7] = 7.0
      ;({})[8] = 8.0
      ;({})[9] = 9.0
      ;({})[10] = 10.0
      _FOR_ = 1
      for _FORV_14_ = _FOR_, _FOR_, _FOR_ do
        table.insert({}, _FORV_14_)
      end
      L17_218 = {}
      break 
    end
    if _UPVALUE9_ == 3 then
      L57_57(_UPVALUE0_, L22_22.Headshot, L7_208, L4_205 + 0 * L9_210, L6_207, "Headshot")
      L57_57(_UPVALUE0_, "Headshot Mode 1", L7_208, L4_205 + 1 * L9_210, L6_207, "BigHead1")
      L57_57(_UPVALUE0_, "Headshot Mode 2", L7_208, L4_205 + 2 * L9_210, L6_207, "BigHead2")
      L57_57(_UPVALUE0_, "Headshot Mode 3", L7_208, L4_205 + 3 * L9_210, L6_207, "BigHead3")
      L57_57(_UPVALUE0_, "Headshot Mode 4", L7_208, L4_205 + 4 * L9_210, L6_207, "BigHead4")
      L57_57(_UPVALUE0_, "Headshot Mode 5", L7_208, L4_205 + 5 * L9_210, L6_207, "BigHead5")
      L57_57(_UPVALUE0_, L22_22.NoRecoil, L8_209, L4_205 + 0 * L9_210, L6_207, "NoRecoil")
      L57_57(_UPVALUE0_, "Less Recoil", L8_209, L4_205 + 1 * L9_210, L6_207, "LessRecoil")
      L57_57(_UPVALUE0_, L22_22.Crosshair, L8_209, L4_205 + 2 * L9_210, L6_207, "Crosshair")
      L57_57(_UPVALUE0_, L22_22.SmallScope, L8_209, L4_205 + 3 * L9_210, L6_207, "SmallScope")
    else
      if _UPVALUE9_ == 4 then
        L57_57(_UPVALUE0_, L22_22.Fps165, L7_208, L4_205, L6_207, "Fps165")
        L57_57(_UPVALUE0_, L22_22.NoGrass, L8_209, L4_205, L6_207, "NoGrass")
        L57_57(_UPVALUE0_, L22_22.IpadView, L7_208, L4_205 + L9_210, L6_207, "IpadView")
        L57_57(_UPVALUE0_, L22_22.FastLanding, L8_209, L4_205 + L9_210, L6_207, "FastLanding")
        L57_57(_UPVALUE0_, L22_22.VehiclesFlying, L7_208, L4_205 + L9_210 * 2, L6_207, "VehiclesFlying")
        L16_217 = "CharacterSpeed"
        L57_57(_UPVALUE0_, L22_22.CharacterSpeed, L8_209, L4_205 + L9_210 * 2, L6_207, L16_217)
        break 
      end
      if _UPVALUE9_ == 5 then
        local L11_212 = 15
        local L12_213 = L3_204
        L13_214, L14_215, L15_216 = L26_26(_UPVALUE5_)
        for L16_217, L17_218 in L13_214, L14_215, L15_216 do
          local L18_219 = L29_29.floor((L16_217 - 1) / 4)
          local L19_220 = (L16_217 - 1) % 4
          local L20_221 = L12_213 + L19_220 * (50 + L11_212)
          local L21_222 = L4_205 + L18_219 * (50 + L11_212)
          L53_53(_UPVALUE0_, L20_221, L21_222, 50, 50, L17_218, 200)
          if _G.CodexConfig.ThemeColor == L16_217 then
            L55_55(_UPVALUE0_, L20_221 - 4, L21_222 - 4, 50 + 8, 50 + 8, _UPVALUE27_(1, 1, 1, 1), 199)
          else
            L55_55(_UPVALUE0_, L20_221, L21_222, 50, 50, _UPVALUE27_(0.5, 0.5, 0.5, 1), 199)
          end
          local L22_223 = L16_217
          repeat
            _UPVALUE17_(_UPVALUE0_, L20_221, L21_222, 50, 50, 900, function()
              _G.CodexConfig.ThemeColor = L22_223
              L32_32()
              
            end)
          until true
        end
      end
    end
  end
  local L10_211 = true
  _UPVALUE18_ = L10_211
end

function L33_33(A0_255)
  _FOR_, _FOR_, _FOR_ = L26_26(L20_20)
  for _FORV_5_, L6_261 in _FOR_, _FOR_, _FOR_ do
    if _G.CodexConfig[L6_261] == true then
      _G.CodexConfig[L6_261] = false
      
    end
    
  end
  if L1_256 then
    if L32_32 then
      L25_25(L32_32)
    end
    local L2_257 = L25_25
    L2_257(function()
      if slua_GameFrontendHUD then
        local L0_263 = slua_GameFrontendHUD:GetPlayerController()
      end
      if L0_263 then
        local L1_264 = L0_263:GetPlayerSafety()
        if L1_264 and L1_264.ApplySpeedHack then
          L1_264:ApplySpeedHack()
        end
      end
    end)
  end
  if A0_255 then
    L2_257 = print
    local L5_260 = A0_255
    local L4_259 = L28_28(L5_260)
    local L3_258 = "[MENU] AUTO-RESET ALL OFF: " .. L4_259
    L2_257(L3_258)
  end
end

function L34_34(A0_265)
  _FOR_, _FOR_, _FOR_ = L26_26(L21_21)
  for _FORV_5_, L6_271 in _FOR_, _FOR_, _FOR_ do
    if _G.CodexConfig[L6_271] ~= 1.0 then
      _G.CodexConfig[L6_271] = 1.0
      
    end
    
  end
  if L1_266 and L32_32 then
    local L2_267 = L25_25
    L2_267(L32_32)
  end
  if A0_265 then
    L2_267 = print
    local L5_270 = A0_265
    local L4_269 = L28_28(L5_270)
    local L3_268 = "[MENU] AIMBOT VALUES RESET: " .. L4_269
    L2_267(L3_268)
  end
end

function L60_60()
  if _UPVALUE0_ and _UPVALUE0_.btn and _UPVALUE1_(_UPVALUE0_.btn) then
    return
  end
  _UPVALUE0_ = nil
  local L0_273 = L25_25
  L0_273(function()
    local L0_274 = _UPVALUE0_()
    if not L0_274 then
      return
    end
    _UPVALUE1_ = {}
    local L1_275 = 30
    local L2_276 = 20
    local L3_277 = 40
    local L4_278 = 40
    L25_25(function()
      _UPVALUE0_.text = CGame:NewObjectFromPath("/Script/UMG.TextBlock", L0_274)
      if _UPVALUE0_.text and _UPVALUE3_(_UPVALUE0_.text) then
        _UPVALUE0_.text:SetText("X")
        if _UPVALUE4_ then
          _UPVALUE0_.text:SetColorAndOpacity(_UPVALUE4_(_UPVALUE5_.accent))
        else
          _UPVALUE0_.text:SetColorAndOpacity(_UPVALUE5_.accent)
        end
        if _UPVALUE0_.text.Font then
          _UPVALUE0_.text.Font.Size = 30
          _UPVALUE0_.text.Font = _UPVALUE0_.text.Font
        end
        _UPVALUE0_.text:SetWidgetVisibility(UEnums.ESlateVisibility.SelfHitTestInvisible)
        local L0_279 = L0_274:AddChildToCanvas(_UPVALUE0_.text)
        if L0_279 then
          L0_279:SetAutoSize(true)
          L0_279:SetAlignment(_UPVALUE6_(0.5, 0.5))
          L0_279:SetPosition(_UPVALUE6_(L1_275 + L3_277 * 0.5, L2_276 + L4_278 * 0.5))
          local L3_282 = 12001
          L1_280(L2_281, L3_282)
        end
      end
    end)
    L25_25(function()
      _UPVALUE0_.btn = CGame:NewObjectFromPath("/Script/UMG.Button", L0_274)
      if _UPVALUE0_.btn and _UPVALUE3_(_UPVALUE0_.btn) then
        L25_25(function()
          local L0_286 = _UPVALUE0_.btn.SetColorAndOpacity
          L0_286(_UPVALUE0_.btn, _UPVALUE1_.transparent)
        end)
        L25_25(function()
          local L0_287 = _UPVALUE0_.btn.SetBackgroundColor
          L0_287(_UPVALUE0_.btn, _UPVALUE1_.transparent)
        end)
        L25_25(function()
          L1_289 = _UPVALUE0_.btn
          local L0_288 = _UPVALUE0_.btn.SetWidgetVisibility
          local L2_290 = UEnums.ESlateVisibility.Visible
          L0_288(L1_289, L2_290)
        end)
        local L0_283 = L0_274:AddChildToCanvas(_UPVALUE0_.btn)
        if L0_283 then
          L0_283:SetAutoSize(false)
          L0_283:SetPosition(_UPVALUE6_(L1_275, L2_276))
          L0_283:SetSize(_UPVALUE6_(L3_277, L4_278))
          L0_283:SetZOrder(12002)
        end
        local L1_284 = L25_25
        
        function L2_285()
          if _UPVALUE0_.btn.OnClicked then
            local L0_291 = _UPVALUE0_.btn.OnClicked.Add
            L0_291(_UPVALUE0_.btn.OnClicked, function()
              L25_25(function()
                if not (_UPVALUE0_ and _UPVALUE1_) or not _UPVALUE2_(_UPVALUE1_) then
                  L32_32()
                  _UPVALUE0_ = true
                else
                  local L1_293 = _UPVALUE1_
                  local L2_294 = UEnums.ESlateVisibility.Collapsed
                  _UPVALUE1_.SetWidgetVisibility(L1_293, L2_294)
                  local L0_292 = false
                  _UPVALUE0_ = L0_292
                end
              end)
            end)
          end
        end
        
        L1_284(L2_285)
      end
    end)
  end)
end

L25_25(function()
  if slua_GameFrontendHUD then
    local L0_295 = slua_GameFrontendHUD:GetPlayerController()
  end
  if L0_295 and _UPVALUE1_(L0_295) then
    L60_60()
    L0_295:AddGameTimer(3, true, function()
      if not (_UPVALUE0_ and _UPVALUE0_.btn) or not _UPVALUE1_(_UPVALUE0_.btn) then
        _UPVALUE0_ = nil
        local L0_296 = L60_60
        L0_296()
      end
    end)
  end
end)

function L61_61()
  L25_25(function()
    _G._MENU_tickCount = _G._MENU_tickCount + 1
    
    L25_25(function()
      local L0_303 = slua.getWorld()
      L0_297 = L0_303
    end)
    local L1_298
    L25_25(function()
      local L0_304 = L23_23("GameLua.GameCore.Data.GameplayData")
      if L0_304 then
        local L1_305 = L0_304.GetPlayerController()
        if L1_305 and _UPVALUE1_(L1_305) then
          local L2_306 = L1_305:GetPlayerSafety()
          if L2_306 and _UPVALUE1_(L2_306) then
            L1_298 = L2_306.Object
          end
        end
      end
    end)
    local L2_299 = _G._MENU_monitorWorld
    if (L2_299 ~= nil or L0_297 ~= nil) and L2_299 ~= L0_297 then
      print("[MENU] TRIGGER 1: world changed")
      L33_33("world changed")
      L34_34("world changed")
    end
    _G._MENU_monitorWorld = L0_297
    
    L25_25(function()
      local L0_307 = L23_23("GameLua.GameCore.Data.GameplayData")
      if L0_307 then
        local L1_308 = L0_307.GetAllPlayerCharacters()
        if L1_308 and 10 < #L1_308 then
          L3_300 = true
        end
      end
    end)
    if L3_300 then
      _G._MENU_nilStreak = 0
    else
      _G._MENU_nilStreak = _G._MENU_nilStreak + 1
    end
    if _G._MENU_wasInMatch and not L3_300 and _G._MENU_nilStreak >= 2 then
      print("[MENU] TRIGGER 2: match exited")
      L33_33("match exited")
      L34_34("match exited")
      _G._MENU_nilStreak = 0
    end
    _G._MENU_wasInMatch = L3_300
    if L1_298 ~= nil and _G._MENU_lastPlayerObj ~= nil and L1_298 ~= _G._MENU_lastPlayerObj then
      print("[MENU] TRIGGER 3: new match spawn")
      if L3_300 and not _G._MENU_wasInMatch then
        L33_33("new match spawn")
      end
      local L5_302 = "new match spawn"
      L34_34(L5_302)
    end
    if L1_298 ~= nil then
      local _G._MENU_lastPlayerObj = L1_298
    end
  end)
  L25_25(function()
    local L0_309 = L23_23("common.time_ticker")
    if L0_309 and L0_309.AddTimerOnce then
      L0_309.AddTimerOnce(0.5, L61_61)
    end
  end)
end

L25_25(function()
  local L0_310 = L23_23("common.time_ticker")
  if L0_310 and L0_310.AddTimerOnce then
    L0_310.AddTimerOnce(2.0, L61_61)
  end
end)
L25_25(function()
  if slua_GameFrontendHUD then
    local L0_311 = slua_GameFrontendHUD:GetPlayerController()
  end
  if L0_311 and _UPVALUE1_(L0_311) then
    L0_311:AddGameTimer(1, true, function()
      L25_25(L61_61)
    end)
  end
end)
local ({}).ctor = function(A0_312)
end

function L0_0._PostConstruct(A0_313)
  L0_0.__super._PostConstruct(A0_313)
  local L1_314 = A0_313.InitAddSpecialMoveInfo
  L1_314(A0_313)
  A0_313.bCanNearDeathGiveup = true
  L1_314 = print
  if bWriteLog then
    local L2_315 = "BRPlayerCharacterBase:_PostConstruct bCanNearDeathGiveup true"
  end
  L1_314(L2_315)
end

function L0_0.ApplySpeedHack(A0_316)
  if _G.CodexConfig then
    local L1_317 = _G.CodexConfig.CharacterSpeed
  end
  local L2_318 = A0_316.AttrModifyComponent
  if L2_318 and L2_318.ConfigAttrModifyList then
    L7_323 = 1
    for L8_324 = _FOR_, _FOR_, L7_323 do
      if L2_318.ConfigAttrModifyList:Get(L8_324) and L2_318.ConfigAttrModifyList:Get(L8_324).AttrModifyItemName then
        local L11_327 = L2_318.ConfigAttrModifyList:Get(L8_324).AttrModifyItemName
        local L10_326 = L28_28(L11_327)
        L11_327 = L17_17[L10_326]
        if L11_327 and L28_28(L2_318.ConfigAttrModifyList:Get(L8_324).AttrName) == L11_327.Attr then
          L2_318.ConfigAttrModifyList:Get(L8_324).IsEnable = L1_317
          if L1_317 then
            L2_318.ConfigAttrModifyList:Get(L8_324).ModifierValue = L11_327.Boost
          else
            L2_318.ConfigAttrModifyList:Get(L8_324).ModifierValue = L11_327.Orig
          end
          
          L2_318.ConfigAttrModifyList:Set(L8_324, L9_325)
          local L3_319 = 0 + 1
        end
      end
    end
    if 0 < L3_319 then
      
    end
  end
  if slua.isValid(A0_316.STCharacterMovement) then
    if L1_317 then
      A0_316.STCharacterMovement.MaxWalkSpeed = L18_18
    else
      local L5_321 = L19_19
      L4_320.MaxWalkSpeed = L5_321
    end
  end
end

function L0_0.ReceiveBeginPlay(A0_329)
  L0_0.__super.ReceiveBeginPlay(A0_329)
  A0_329:AddControlEvent(A0_329, "MovementModeChangedDelegate", A0_329.HandleOnMovementModeChangedNew, A0_329)
  if A0_329:HasAuthority() and A0_329:CheckAddCheckFallingDistanceComponent() and slua.isValid((L24_24("CheckFallingDistanceComponent"))) and not slua.isValid(A0_329:GetComponentByClass((L24_24("CheckFallingDistanceComponent")))) then
    if bWriteLog then
    end
  end
  if slua.isValid(A0_329.STCharacterMovement) then
    A0_329.STCharacterMovement.bPositiveBlowUp = true
  end
  if A0_329.Role == L1_1.ROLE_AutonomousProxy then
    A0_329:AddControlEvent(A0_329, "OnPawnStateDisabled", A0_329.OnPawnStateChange, A0_329)
    A0_329:AddControlEvent(A0_329, "OnPawnStateEnabled", A0_329.OnPawnStateChange, A0_329)
    local L4_333 = "OnAttrChangeEventDelegate"
    AttrName, ({})[1] = {}, "bCanSelfRescue"
    A0_329:AddControlEventConditionOnly(A0_329, L4_333, {}, A0_329.CharacterAttrChangeEvent, A0_329)
  end
  if Client then
    if bWriteLog then
    end
    printf("BRPlayerCharacterBase:ReceiveBeginPlay, PlayerKey:%u ", A0_329.PlayerKey)
    L14_14.AddCharacter(A0_329.Object)
    L25_25(function()
      A0_329:ApplySpeedHack()
    end)
    
    function L3_332()
      local L0_337 = _UPVALUE0_:GetPlayerControllerSafety()
      if slua.isValid(L0_337) then
        local L1_338 = L0_337.AddGameTimer
        L1_338(L0_337, 0.5, true, function()
          if not _G.CodexConfig or not _G.CodexConfig.CharacterSpeed then
            return
          end
          if not slua.isValid(_UPVALUE1_) then
            return
          end
          if slua.isValid(_UPVALUE1_.STCharacterMovement) and _UPVALUE1_.STCharacterMovement.MaxWalkSpeed < L18_18 - 5.0 then
            local L0_339 = _UPVALUE1_.ApplySpeedHack
            L0_339(_UPVALUE1_)
            L0_339 = print
            local L1_340 = "[SPEED] re-enforced (was reset by game)"
            L0_339(L1_340)
          end
        end)
      end
    end
    
    break 
  end
  local L2_331 = A0_329
  local L3_332 = EVENTTYPE_INGAME_NORMAL
  L4_333 = EVENTID_GAME_MODE_STATE_CHANGE
  ;({})[1] = "FinishedState"
  local L6_335 = A0_329.HandleFinishedState
  local L7_336 = A0_329
  repeat
    L1_330(L2_331, L3_332, L4_333, L5_334, L6_335, L7_336)
  until true
end

function L0_0.CharacterAttrChangeEvent(A0_341, A1_342, A2_343, A3_344)
  L0_0.__super.CharacterAttrChangeEvent(A0_341, A1_342, A2_343, A3_344)
  if A0_341.Object ~= A1_342 then
    return
  end
  if A0_341.Role == L1_1.ROLE_AutonomousProxy and A2_343 == "bCanSelfRescue" then
    local L4_345 = A0_341:GetPlayerControllerSafety()
    if slua.isValid(L4_345) then
      local L5_346 = L4_345.BroadcastUIMessage
      L5_346(L4_345, "UIMsg_CanSelfRescue", 0, "", "")
    end
  end
end

function L0_0.OnPawnStateChange(A0_347, A1_348)
  print("BRPlayerCharacterBase:OnPawnStateChange:", A1_348)
  if A1_348 == L2_2.SwitchPP then
    local L2_349 = A0_347:GetPlayerControllerSafety()
    if slua.isValid(L2_349) then
      local L3_350 = L2_349.BroadcastUIMessage
      L3_350(L2_349, "UIMsg_FPPModeChange", 0, "", "")
    end
  end
end

function L0_0.HandleFinishedState(A0_351)
  if bWriteLog then
  end
  print("BRPlayerCharacterBase:HandleFinishedState", A0_351.STCharacterMovement)
  if slua.isValid(A0_351.STCharacterMovement) and A0_351.STCharacterMovement.SetDynamicSimpleQueryConfigDisable then
    local L1_352 = L24_24("EDynamicSimpleQueryConfigDisableMask")
    A0_351.STCharacterMovement:SetDynamicSimpleQueryConfigDisable(L1_352.Bit0, true)
  end
end

function L0_0.CheckAddCheckFallingDistanceComponent(A0_353)
  if CGameMode and CGameMode.GameModeType and CGameState and CGameState.GameModeID then
    local L2_355 = tonumber(CGameState.GameModeID)
    
    local L4_357 = not L16_16[L2_355]
    if bWriteLog and bWriteLog then
    end
    print("BRPlayerCharacterBase:CheckAddCheckFallingDistanceComponent:", CGameMode.GameModeType, L2_355, L3_356, L4_357)
    if L3_356 then
    end
    do return L4_357 end
    
  end
  local L1_354 = false
  return L1_354
end

function L0_0.LuaHandleParachuteStateChanged(A0_359, A1_360, A2_361)
  L0_0.__super.LuaHandleParachuteStateChanged(A0_359, A1_360, A2_361)
  if not Client then
    local L3_362 = A0_359:GetPlayerControllerSafety()
    if slua.isValid(L3_362) and L3_362.CheckParachuteOpenFeature then
      if A2_361 == L6_6.PS_Opening then
        if L3_362.CheckParachuteOpenFeature.SatrtCheckShowParachuteCloseUI then
          L3_362.CheckParachuteOpenFeature:SatrtCheckShowParachuteCloseUI()
        end
      elseif A2_361 == L6_6.PS_None then
        if L3_362.CheckParachuteOpenFeature.RecoverParachuteOpenParam then
          L3_362.CheckParachuteOpenFeature:RecoverParachuteOpenParam()
        end
        if L3_362.CheckParachuteOpenFeature.ClearTimerAndState then
          local L4_363 = L3_362.CheckParachuteOpenFeature.ClearTimerAndState
          L4_363(L3_362.CheckParachuteOpenFeature)
        end
      end
    end
  end
end

function L0_0.OnLanded(A0_364)
  printf("BRPlayerCharacterBase:OnLanded PlayerKey:%d", A0_364.PlayerKey)
  if A0_364.HandleOnLanded then
    A0_364:HandleOnLanded(-1)
  end
  if not Client then
    local L1_365 = A0_364:GetPlayerControllerSafety()
    if slua.isValid(L1_365) and L1_365.CheckParachuteOpenFeature then
      if L1_365.CheckParachuteOpenFeature.ClearTimerAndState then
        L1_365.CheckParachuteOpenFeature:ClearTimerAndState()
      end
      if L1_365.CheckParachuteOpenFeature.ResetCheckShowUI then
        local L2_366 = L1_365.CheckParachuteOpenFeature.ResetCheckShowUI
        L2_366(L1_365.CheckParachuteOpenFeature)
      end
    end
  end
end

function L0_0.ReceiveEndPlay(A0_367, A1_368)
  local L2_369 = L0_0.__super.ReceiveEndPlay
  L2_369(A0_367, A1_368)
  L2_369 = Client
  if L2_369 then
    L2_369 = L14_14.RemoveCharacter
    L2_369(A0_367.Object)
  end
end

function L0_0.IsWarGameMode(A0_370)
  local L1_371 = L14_14:GetGameState()
  if slua.isValid(L1_371) then
    local L3_373 = Game
    if Game.IsClassOf(L3_373, L1_371, L11_11) then
      L3_373 = L10_10.EWarGameMode
      return L1_371.GameModeType == L3_373
  end
  else
    local L2_372 = false
    return L2_372
  end
end

function L0_0.BPOnRecycled(A0_374)
  if bWriteLog then
    local L3_377 = "%s BPOnRecycled()"
    local L4_378 = Game.GetPlainName
    L4_378 = L4_378(Game, A0_374.Object)
  end
  print((L30_30.format(L3_377, L4_378, L4_378(Game, A0_374.Object))))
  if Client then
    L2_376 = A0_374
    local L1_375 = A0_374.ResetMeshRelativeLocationAndRotation
    L1_375(L2_376)
  end
end

function L0_0.BPOnRespawned(A0_379)
  if bWriteLog then
    local L3_382 = "%s BPOnRespawned()"
    local L4_383 = Game.GetPlainName
    L4_383 = L4_383(Game, A0_379.Object)
  end
  print((L30_30.format(L3_382, L4_383, L4_383(Game, A0_379.Object))))
  if Client then
    L2_381 = A0_379
    local L1_380 = A0_379.ResetMeshRelativeLocationAndRotation
    L1_380(L2_381)
  end
end

function L0_0.ReceiveOnRecycle(A0_384)
  if bWriteLog then
    local L3_387 = "%s IReusable:ReceiveOnRecycle()"
    local L4_388 = Game.GetPlainName
    L4_388 = L4_388(Game, A0_384.Object)
  end
  print((L30_30.format(L3_387, L4_388, L4_388(Game, A0_384.Object))))
  if Client then
    local L1_385 = A0_384.ResetMeshRelativeLocationAndRotation
    L1_385(A0_384)
    L1_385 = L14_14.RemoveCharacter
    local L2_386 = A0_384.Object
    L1_385(L2_386)
  end
end

function L0_0.ReceiveOnSpawn(A0_389)
  if bWriteLog then
    local L3_392 = "%s IReusable:ReceiveOnSpawn()"
    local L4_393 = Game.GetPlainName
    L4_393 = L4_393(Game, A0_389.Object)
  end
  print((L30_30.format(L3_392, L4_393, L4_393(Game, A0_389.Object))))
  if Client then
    local L1_390 = A0_389.ResetMeshRelativeLocationAndRotation
    L1_390(A0_389)
    L1_390 = L14_14.AddCharacter
    local L2_391 = A0_389.Object
    L1_390(L2_391)
  end
end

function L0_0.ResetMeshRelativeLocationAndRotation(A0_394)
  if Game:IsValid(A0_394.Object) and Game:IsValid(A0_394.Mesh) then
    local L1_395 = FRotator(0, -90, 0)
    local L2_396 = FVector(0, 0, 0)
    if A0_394.Mesh.K2_SetRelativeRotation then
      A0_394.Mesh:K2_SetRelativeRotation(L1_395, false, nil, false)
    end
    A0_394:CacheInitialMeshOffset(L2_396, L1_395)
    local L3_397 = A0_394.Mesh.RelativeRotation
    local L4_398 = A0_394.BaseRotationOffset
    local L6_400 = Game
    local L5_399 = Game.QuatToRotator(L6_400, L4_398)
    L6_400 = print
    if bWriteLog and bWriteLog then
      local L8_402 = "%s ResetMeshRelativeLocationAndRotation() Mesh.RelativeRotation: %s %s %s   Pawn.BaseRotationOffset:%s %s %s "
      local L9_403 = Game:GetPlainName(A0_394.Object)
      local L10_404 = L28_28(L3_397.Pitch)
      local L11_405 = L28_28(L3_397.Yaw)
      local L12_406 = L28_28(L3_397.Roll)
      local L13_407 = L28_28(L5_399.Pitch)
      local L14_408 = L28_28(L5_399.Yaw)
      local L7_401 = L30_30.format(L8_402, L9_403, L10_404, L11_405, L12_406, L13_407, L14_408, L28_28(L5_399.Roll))
    end
    L6_400(L7_401)
  end
end

function L0_0.HandleOnMovementModeChangedNew(A0_409)
  if bWriteLog then
  end
  print("BRPlayerCharacterBase:HandleOnMovementModeChanged11")
  if Game:IsValid(A0_409.STCharacterMovement) and A0_409.STCharacterMovement.MovementMode == L7_7.MOVE_Swimming and A0_409:CheckBaseIsMoveable() then
    if bWriteLog then
    end
    print("BRPlayerCharacterBase:HandleOnMovementModeChanged22")
    A0_409.CharacterMovement:SetBase(nil, "", true)
  end
  if A0_409.Role == L1_1.ROLE_AutonomousProxy and Game:IsValid(A0_409.STCharacterMovement) and A0_409.STCharacterMovement.MovementMode == L7_7.MOVE_Walking and UIManager.UI_Config_InGame.ParachuteOpenUI then
    if bWriteLog then
    end
    print("BRPlayerCharacterBase:HandleOnMovementModeChangedNew CloseUI")
    local L1_410 = UIManager.CloseUI
    local L2_411 = UIManager.UI_Config_InGame.ParachuteOpenUI
    L1_410(L2_411)
  end
end

function L0_0.BPOnMissPlayerDamageRecord(A0_412)
end

function L0_0.PreAttachedToVehicle(A0_413)
  local L1_414 = L12_12.IsDedicatedServer(A0_413)
  if not L1_414 then
    return
  end
  local L2_415 = A0_413:GetPlayerControllerSafety()
  if not slua.isValid(L2_415) then
    return
  end
  local L3_416 = A0_413.CharacterAvatarComp2_BP
  if not slua.isValid(L3_416) then
    return
  end
  local L4_417 = L23_23("GameLua.Activity.Commercialize.GamePlay.CommerAvatarDataUtil")
  local L5_418 = L4_417:ChangeVehicleSkinByClothes(L2_415, L3_416)
  local L6_419 = L24_24("ESTExtraVehicleShapeType")
  if L5_418 then
    local L7_420 = L24_24("AvatarUtils")
    if L7_420.GetVehicleShapeBySkinID(L5_418) == L6_419.VST_Horse then
      local L8_421 = A0_413:GetPlayerStateSafety()
      if slua.isValid(L8_421) then
        if bWriteLog then
        end
        print("  BRPlayerCharacterBase:PreAttachedToVehicle. changedVehicleId: " .. L28_28(L5_418))
        L10_423 = L8_421
        local L9_422 = L8_421.AddGeneralCount
        L9_422(L10_423, 468, 1, false)
      end
    end
  end
end

function L0_0.ParachuteJump(A0_424)
  local L1_425 = A0_424:GetControllerSafety()
  if slua.isValid(L1_425) then
    if not A0_424:GetEnsure() then
      if L1_425:GetCurrentStateType() ~= L8_8.State_ParachuteJump and L1_425:GetCurrentStateType() ~= L8_8.State_ParachuteOpen then
        A0_424:SwitchPoseState(L9_9.Stand, true, true, true, false)
        L1_425:ReInitParachuteItem()
        L1_425:ServerChangeStatePC(L8_8.State_ParachuteJump)
      end
      if bWriteLog then
      end
      print("BRPlayerCharacterBase:ParachuteJump over")
    else
      local L2_426 = EventSystem.postEvent
      L2_426(EventSystem, EVENTTYPE_INGAME_NORMAL, EVENTID_AI_CALL_PARACHUTE_JUMP, A0_424.Object)
      L2_426 = print
      if bWriteLog then
        local L3_427 = "BRPlayerCharacterBase:ParachuteJump AI JUMP over, Loc="
      end
      local L4_428 = L28_28
      local L5_429 = A0_424:K2_GetActorLocation().ToString
      L5_429 = L5_429((A0_424:K2_GetActorLocation()))
      L4_428, L5_429 = L4_428(L5_429, L5_429((A0_424:K2_GetActorLocation())))
      L2_426(L3_427, L4_428, L5_429, L4_428(L5_429, L5_429((A0_424:K2_GetActorLocation()))))
    end
  end
end

function L0_0.OnMovementBaseChangedEvent(A0_430, A1_431, A2_432, A3_433)
  if A1_431 ~= A0_430.Object then
    return
  end
  if bWriteLog then
  end
  print((L30_30.format("BRPlayerCharacterBase:OnMovementBaseChangedEvent %s, Base: %s -> %s", A1_431, A3_433, A2_432)))
  if A0_430:GetMedievalCraneFromBase(A2_432) and A0_430:GetMedievalCraneFromBase(A2_432).AddCharacter then
  else
    local L4_434 = A0_430:GetMedievalCraneFromBase(A3_433)
    if L4_434 and L4_434.RemoveCharacter then
      local L5_435 = L4_434.RemoveCharacter
      L5_435(L4_434, A0_430.Object)
    end
  end
end

function L0_0.GetMedievalCraneFromBase(A0_436, A1_437)
  if not slua.isValid(A1_437) or not A1_437.GetOwner then
    return
  end
  local L2_438 = A1_437:GetOwner()
  if not slua.isValid(L2_438) then
    return
  end
  local L3_439 = L2_438.AddCharacter
  if not L3_439 then
    return
  end
  return L2_438
end

function L0_0.CheckForbidFlaregun(A0_440)
  local L1_441 = A0_440:GetPlayerStateSafety()
  if not slua.isValid(L1_441) then
    return false
  end
  if L1_441.CanUseFlaregun == false and A0_440:IsLocallyControlled() and slua.isValid((A0_440:GetPlayerControllerSafety())) then
    local L3_443 = A0_440:GetPlayerControllerSafety().DisplayGameTipWithMsgID
    L3_443 = L3_443(A0_440:GetPlayerControllerSafety(), 48532)
  end
  local L2_442 = not L1_441.CanUseFlaregun
  return L2_442
end

function L0_0.ServerRPC_NearDeathGiveupRescue(A0_444)
  A0_444:HandleNearDeathGiveupRescue()
end

function L0_0.HandleNearDeathGiveupRescue(A0_445)
  local L1_446 = A0_445.NearDeatchComponent
  if A0_445:IsNearDeath() and slua.isValid(L1_446) and A0_445.bCanNearDeathGiveup == true then
    local L2_447 = A0_445:GetPlayerStateSafety()
    if slua.isValid(L2_447) then
      L2_447:AddGeneralCount(1613, 1, false)
    end
    local L3_448 = L1_446.TriggerGotoDieExplictly
    L3_448(L1_446, A0_445.Object)
  end
end

function L0_0.RPC_Server_GmPlayAction(A0_449, A1_450)
  if bWriteLog then
  end
  log("  BRPlayerCharacterBase:RPC_Server_GmPlayAction.  actionId: " .. L28_28(A1_450))
  if USTExtraBlueprintFunctionLibrary.IsDevelopment() then
    if bWriteLog then
    end
    log("  BRPlayerCharacterBase:RPC_Server_GmPlayAction. IsDevelopment actionId: " .. L28_28(A1_450))
    L3_452 = A0_449
    local L2_451 = A0_449.MulticastRPC_GmPlayAction
    L2_451(L3_452, A1_450)
  end
end

function L0_0.MulticastRPC_GmPlayAction(A0_453, A1_454)
  if not Client then
    return
  end
  if bWriteLog then
  end
  log("  BRPlayerCharacterBase:MulticastRPC_GmPlayAction.  actionId: " .. L28_28(A1_454))
  local L2_455 = A0_453:GetPlayEmoteComponent()
  if not slua.isValid(L2_455) then
    return
  end
  local L3_456 = L23_23("common.log_filter")
  L3_456.SetLogTreeEnable(true)
  local L4_457 = CDataTable.GetTableData("EmoteBPTable", A1_454)
  if not L4_457 then
    return
  end
  local L5_458 = L4_457.Path
  local L6_459 = slua.loadObject(L5_458)
  
  local L8_461 = L6_459()
  L2_455:OnLoadEmoteAssetBegin(L8_461, A1_454, L7_460, "")
  if bWriteLog then
  end
  log("  BRPlayerCharacterBase:MulticastRPC_GmPlayAction. assetsArray:Num(): " .. L28_28(L7_460:Num()))
  local L9_462 = FuncUtil.LuaArrayToTable(L7_460)
  local L10_463 = L23_23("common.asset_util")
  
  function L11_464()
    L2_455:OnLoadEmoteAssetEnd(L8_461, A1_454, 0)
  end
  
  L10_463.GetAssetsArrayAsyncParallel(L9_462, L11_464)
end

function L0_0.RPC_Client_SetShouldCheckPassWall(A0_465, A1_466)
  if bWriteLog then
  end
  print("BRPlayerCharacterBase:RPC_Client_SetShouldCheckPassWall " .. L28_28(A1_466))
  if slua.isValid(A0_465.ParachuteComponent) then
    local L2_467 = A0_465.ParachuteComponent
    L2_467.bServerSyncShouldCheckPassWall = A1_466
  end
end

function L0_0.OnPlayerEnterCarryBoxState(A0_468)
  A0_468.Super:OnPlayerEnterCarryBoxState()
  local L1_469 = A0_468:GetPlayerNameSafety()
  if bWriteLog then
    local L4_472 = "DeadBoxLog BRPlayerCharacterBase:OnPlayerEnterCarryBoxState Role:%s PlayerKey:%s Name:%s"
    local L5_473 = L28_28(A0_468.Role)
    local L6_474 = L28_28(A0_468.PlayerKey)
  end
  print((L30_30.format(L4_472, L5_473, L6_474, L28_28(L1_469))))
  if A0_468.CarryDeadBoxFeature then
    L3_471 = A0_468.CarryDeadBoxFeature
    local L2_470 = A0_468.CarryDeadBoxFeature.OnPlayerEnterCarryBoxState
    L2_470(L3_471)
  end
end

function L0_0.OnPlayerLeaveCarryBoxState(A0_475, A1_476)
  A0_475.Super:OnPlayerLeaveCarryBoxState(A1_476)
  local L2_477 = A0_475:GetPlayerNameSafety()
  if bWriteLog then
    local L6_481 = L28_28(A0_475.Role)
    local L7_482 = L28_28(A0_475.PlayerKey)
    local L8_483 = L28_28(L2_477)
  end
  print((L30_30.format("DeadBoxLog BRPlayerCharacterBase:OnPlayerLeaveCarryBoxState Role:%s PlayerKey:%s Name:%s bInIsInterrupt:%s", L6_481, L7_482, L8_483, L28_28(A1_476))))
  if A0_475.CarryDeadBoxFeature then
    L4_479 = A0_475.CarryDeadBoxFeature
    local L3_478 = A0_475.CarryDeadBoxFeature.OnPlayerLeaveCarryBoxState
    L3_478(L4_479, A1_476)
    
  end
end

function L0_0.ServerRPC_CarryDeadBox(A0_484, A1_485)
  if slua.isValid(A1_485) and Game:IsClassOf(A1_485, L24_24("/Script/ShadowTrackerExtra.PlayerTombBox")) and A0_484.CarryDeadBoxFeature then
    local L2_486 = A0_484.CarryDeadBoxFeature.CarryDeadBox
    
    L2_486(L3_487, A1_485)
    
  end
end

function L0_0.SetAreaID(A0_489, A1_490)
  A0_489:SetAttrValue("AreaID", A1_490, -1)
end

function L0_0.GetAreaID(A0_491)
  return L29_29.floor(A0_491:GetAttrValue("AreaID") + 0.5)
end

function L0_0.CannotChangeIntoPetSpectator(A0_492)
  if bWriteLog then
  end
  print("BRPlayerCharacterBase:CannotChangeIntoPetSpectator")
  local L1_493 = A0_492.bCannotChangeIntoPetSpectator
  return L1_493
end

function L0_0.DoModChangeToBT(A0_494)
  if bWriteLog then
  end
  print((L30_30.format("BRPlayerCharacterBase:DoModChangeToBT, PlayerKey=%s", L28_28(A0_494.PlayerKey))))
  if A0_494:HasState(L2_2.SpecialSuit) then
    local L1_495 = A0_494.TriggerEntrySkillWithID
    L1_495(A0_494, 4301101, true)
    L1_495 = print
    if bWriteLog then
      local L3_497 = "BRPlayerCharacterBase:DoModChangeToBT, PlayerKey=%s, HasState(EPawnState.SpecialSuit)"
      local L2_496 = L30_30.format(L3_497, L28_28(A0_494.PlayerKey))
    end
    L1_495(L2_496)
  end
end

function L0_0.SwitchCameraToParachuteOpening(A0_498)
  if bWriteLog then
  end
  print("BRPlayerCharacterBase:SwitchCameraToParachuteOpening")
  A0_498.Super:SwitchCameraToParachuteOpening()
  if A0_498.ParachuteFormation and A0_498.ParachuteFormation.ShouldApplyFormationCamera and A0_498.ParachuteFormation:ShouldApplyFormationCamera() then
    A0_498.ParachuteFormation:OverlayFormationCameraParams()
  end
end

function L0_0.SwitchCameraToParachuteFalling(A0_499)
  if bWriteLog then
  end
  print("BRPlayerCharacterBase:SwitchCameraToParachuteFalling")
  A0_499.Super:SwitchCameraToParachuteFalling()
  if A0_499.ParachuteFormation and A0_499.ParachuteFormation.ShouldApplyFormationCamera and A0_499.ParachuteFormation:ShouldApplyFormationCamera() then
    A0_499.ParachuteFormation:OverlayFormationCameraParams()
  end
end

function L0_0.SwitchCameraToNormal(A0_500)
  if bWriteLog then
  end
  print("BRPlayerCharacterBase:SwitchCameraToNormal")
  A0_500.Super:SwitchCameraToNormal()
  if A0_500.ParachuteFormation and A0_500.ParachuteFormation.OnLandingClearFormationCamera then
    A0_500.ParachuteFormation:OnLandingClearFormationCamera()
  end
end

function L0_0.SwitchWeaponCheck(A0_501, A1_502, A2_503)
  if A0_501:HasState(L2_2.AttachToOther) and slua.isValid((A0_501:GetWeaponBySlot(A1_502))) and L15_15.GetCurrentConfig("AttachToOtherConfig") and L15_15.GetCurrentConfig("AttachToOtherConfig").CheckIsWeaponInBlackList and L15_15.GetCurrentConfig("AttachToOtherConfig").CheckIsWeaponInBlackList((A0_501:GetWeaponBySlot(A1_502):GetWeaponID())) then
    if bWriteLog then
    end
    if Client and slua.isValid((A0_501:GetPlayerControllerSafety())) and A0_501:GetPlayerControllerSafety().Role == L1_1.ROLE_AutonomousProxy then
    end
    return false
  end
  if A0_501:HasState(L2_2.WebSwing) and A1_502 ~= L5_5.SWPS_None and slua.isValid(A0_501.STCharacterMovement) and slua.isValid((A0_501.STCharacterMovement:GetSpecialMoveObjBySpecialMoveType(L3_3.SPECIAL_MOVE_SpiderSwing))) and (A0_501.STCharacterMovement:GetSpecialMoveObjBySpecialMoveType(L3_3.SPECIAL_MOVE_SpiderSwing):GetCurMoveState() == L4_4.Launching or A0_501.STCharacterMovement:GetSpecialMoveObjBySpecialMoveType(L3_3.SPECIAL_MOVE_SpiderSwing):GetCurMoveState() == L4_4.Swinging) then
    if bWriteLog then
      local L8_509 = A0_501.STCharacterMovement:GetSpecialMoveObjBySpecialMoveType(L3_3.SPECIAL_MOVE_SpiderSwing):GetCurMoveState()
      local L7_508 = L28_28(L8_509)
    end
    return false
  end
  L4_505 = A0_501.Super
  local L3_504 = A0_501.Super.SwitchWeaponCheck
  local L5_506 = A1_502
  local L6_507 = A2_503
  return L3_504(L4_505, L5_506, L6_507)
end

local L35_35 = L23_23("class")
local L36_36 = L23_23("GameLua.GameCore.Framework.CharacterBase")
local L37_37 = L35_35(L36_36, nil, L0_0)
local L38_38 = L23_23("combine_class").DeclareFeature
local L39_39 = L37_37
local L40_40 = {}
SkyTransition = "GameLua.Mod.BaseMod.Gameplay.Feature.SkyControl.PlayerCharacterSkyTransitionFeature"
CarryDeadBoxFeature = "GameLua.Mod.Library.GamePlay.Feature.CarryDeadBoxFeature"

SpecialSuitFeature = "GameLua.Mod.Library.GamePlay.Feature.SpecialSuitFeature"

TeleportPawnFeature = "GameLua.Mod.Library.GamePlay.Feature.TeleportPawnFeature"

LifterControl = "GameLua.Mod.BaseMod.Gameplay.Feature.Player.CharacterLifterControlFeature"

FinalKillEffect = "GameLua.Mod.BaseMod.Gameplay.Feature.Player.PlayerCharacterFinalKillEffectFeature"

CampFeature = "GameLua.Mod.BaseMod.Gameplay.Feature.Camp.PlayerCharacterCampFeature"

BuildSkateFeature = "GameLua.Mod.BaseMod.Gameplay.Feature.PlayerCharacterBuildVehicleFeature"

CommonBornlandTransformFeature = "GameLua.Mod.BaseMod.Gameplay.Feature.HeroPropFeature.CommonBornlandTransformFeature"

ParachuteFormation = "GameLua.Mod.BaseMod.Gameplay.Feature.ParachuteFormationFeature"

SpiderSenseFootprintFeature = "GameLua.Mod.Library.GamePlay.Feature.SpiderSenseFootprintFeature"

GeneralShowSpotFeature = "GameLua.Mod.BRMod.Gameplay.Feature.PlayerCharacterGeneralShowSpotFeature"
L40_40[1] = {}
L40_40[2] = L42_42
L40_40[3] = L43_43
L40_40[4] = L44_44
L40_40[5] = L45_45
L40_40[6] = L46_46
L40_40[7] = L47_47
L40_40[8] = L48_48
L40_40[9] = L49_49
L40_40[10] = L50_50
L40_40[11] = L51_51
local L40_40[12] = {}
do return L38_38(L39_39, L40_40, "BRPlayerCharacterBase") end
