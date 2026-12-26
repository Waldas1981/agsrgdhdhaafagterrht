#pragma once
#include "CoreMinimal.h"

class SAMPLEUNREAL_API FHealthComponent
{
public:
    int32 Current = 100;
    int32 Max = 100;

    void Damage(int32 Amount) { Current = FMath::Clamp(Current - Amount, 0, Max); }
    void Heal(int32 Amount)   { Current = FMath::Clamp(Current + Amount, 0, Max); }
};
