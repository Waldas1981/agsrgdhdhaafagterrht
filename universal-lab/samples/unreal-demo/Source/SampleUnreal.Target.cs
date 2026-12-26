using UnrealBuildTool;

public class SampleUnrealTarget : TargetRules
{
    public SampleUnrealTarget(TargetInfo Target) : base(Target)
    {
        Type = TargetType.Game;
        ExtraModuleNames.Add("SampleUnreal");
    }
}
