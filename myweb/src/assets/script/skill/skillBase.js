export class SkillBase{
    constructor(skillId, img, damage, coolingTime, extraSpeed, f) {
        this.skillId = skillId;
        this.img = img;
        this.damage = damage;
        this.coolingTime = coolingTime;
        this.extraSpeed = extraSpeed;
        this.f = f;
    }
}