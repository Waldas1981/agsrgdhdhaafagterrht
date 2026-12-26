#include "CoreMinimal.h"
#include "Misc/AutomationTest.h"
#include "HealthComponent.h"

IMPLEMENT_SIMPLE_AUTOMATION_TEST(FHealthDamageTest, "SampleUnreal.Health.Damage",
    EAutomationTestFlags::ApplicationContextMask | EAutomationTestFlags::SmokeFilter)

bool FHealthDamageTest::RunTest(const FString&)
{
    FHealthComponent H;
    H.Damage(30);
    TestEqual(TEXT("Health after damage"), H.Current, 70);
    return true;
}
