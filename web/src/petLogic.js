import { petById, rewardItems, subjects } from "./data.js";

const clamp = (value) => Math.min(100, Math.max(0, value));

export function defaultInventory() {
  return {
    CORN: 2,
    GRASS: 1,
    FISH: 0,
    BONE: 1,
    SCARF: 1,
    HAT: 0,
    SHIRT: 0,
    STILT_HOUSE: 1,
    TERRACE: 0,
  };
}

/**
 * Returns ordered list of subject IDs – the canonical unlock order.
 */
export function subjectOrder() {
  return subjects.map((s) => s.id);
}

export function createInitialPetState() {
  const species = petById.CUN_PO;
  return {
    species: species.id,
    name: species.displayName,
    level: 1,
    exp: 0,
    happiness: 72,
    hunger: 70,
    health: 74,
    bodySize: 22,
    cleanliness: 68,
    coins: 20,
    stars: 0,
    totalQuestions: 0,
    streakDays: 1,
    bestSubject: "MATH",
    inventory: defaultInventory(),
    // Per-animal progress: { [speciesId]: [completedSubjectId, ...] }
    animalProgress: {},
  };
}

export function normalizePetState(value) {
  const initial = createInitialPetState();
  if (!value || typeof value !== "object") return initial;
  const species = petById[value.species] ? value.species : initial.species;
  return {
    ...initial,
    ...value,
    species,
    name: value.name || petById[species].displayName,
    inventory: {
      ...defaultInventory(),
      ...(value.inventory || {}),
    },
    animalProgress: value.animalProgress || {},
  };
}

/**
 * Get the list of completed subject IDs for a given animal.
 */
export function completedSubjectsFor(petState, speciesId) {
  return petState.animalProgress[speciesId] || [];
}

/**
 * Check whether a subject is unlocked for a given animal.
 * First subject is always unlocked; subsequent subjects unlock when the previous is completed.
 */
export function isSubjectUnlocked(petState, speciesId, subjectId) {
  const order = subjectOrder();
  const index = order.indexOf(subjectId);
  if (index <= 0) return true; // first subject always open
  const completed = completedSubjectsFor(petState, speciesId);
  return completed.includes(order[index - 1]);
}

/**
 * Check whether a subject has been completed for a given animal.
 */
export function isSubjectCompleted(petState, speciesId, subjectId) {
  const completed = completedSubjectsFor(petState, speciesId);
  return completed.includes(subjectId);
}

/**
 * Mark a subject as completed for a given animal.
 */
export function markSubjectCompleted(petState, speciesId, subjectId) {
  const completed = completedSubjectsFor(petState, speciesId);
  if (completed.includes(subjectId)) return petState;
  return {
    ...petState,
    animalProgress: {
      ...petState.animalProgress,
      [speciesId]: [...completed, subjectId],
    },
  };
}

/**
 * Check if all subjects are completed for an animal.
 */
export function isAnimalFullyCompleted(petState, speciesId) {
  const completed = completedSubjectsFor(petState, speciesId);
  return subjects.every((s) => completed.includes(s.id));
}

export function growthScale(petState) {
  return 0.42 + (clamp(Math.max(12, petState.bodySize)) / 100) * 0.98;
}

export function chooseSpecies(petState, speciesId) {
  const species = petById[speciesId];
  return {
    ...petState,
    species: species.id,
    name: species.displayName,
  };
}

export function applyAnswer(petState, correct, subjectId) {
  if (correct) {
    return withExp(petState, 10, {
      bodySize: clamp(petState.bodySize + 18),
      happiness: clamp(petState.happiness + 4),
      hunger: clamp(petState.hunger + 3),
      health: clamp(petState.health + 1),
      stars: petState.stars + 1,
      totalQuestions: petState.totalQuestions + 1,
      bestSubject: subjectId,
    });
  }

  return {
    ...petState,
    bodySize: Math.max(12, petState.bodySize - 12),
    happiness: clamp(petState.happiness - 3),
    hunger: clamp(petState.hunger - 6),
    health: clamp(petState.health - 1),
    totalQuestions: petState.totalQuestions + 1,
  };
}

export function applyReward(petState, reward, correctCount, subjectId) {
  const bonus =
    correctCount === 5
      ? { exp: 20, happiness: 6, hunger: 6, health: 5 }
      : correctCount >= 3
        ? { exp: 12, happiness: 4, hunger: 4, health: 3 }
        : correctCount >= 1
          ? { exp: 6, happiness: 2, hunger: 2, health: 1 }
          : { exp: 4, happiness: 1, hunger: 1, health: 0 };

  const inventory = { ...petState.inventory };
  Object.entries(reward.items).forEach(([itemId, count]) => {
    inventory[itemId] = (inventory[itemId] || 0) + count;
  });

  return withExp(petState, bonus.exp, {
    bodySize: clamp(petState.bodySize + correctCount * 3),
    happiness: clamp(petState.happiness + bonus.happiness),
    hunger: clamp(petState.hunger + bonus.hunger),
    health: clamp(petState.health + bonus.health),
    coins: petState.coins + reward.coins,
    stars: petState.stars + reward.stars,
    bestSubject: subjectId,
    inventory,
  });
}

export function careForPet(petState, actionId) {
  switch (actionId) {
    case "FEED":
      return consumeItem(petState, "CORN", (state) => ({
        ...state,
        hunger: clamp(state.hunger + 18),
        happiness: clamp(state.happiness + 5),
        bodySize: clamp(state.bodySize + 5),
      }));
    case "WASH":
      return {
        petState: {
          ...petState,
          cleanliness: clamp(petState.cleanliness + 16),
          health: clamp(petState.health + 2),
        },
        success: true,
        message: "Sạch rồi!",
      };
    case "PLAY":
      return {
        petState: {
          ...petState,
          happiness: clamp(petState.happiness + 12),
          hunger: clamp(petState.hunger - 4),
          bodySize: clamp(petState.bodySize + 2),
        },
        success: true,
        message: `${petState.name} vui quá!`,
      };
    case "SLEEP":
      return {
        petState: {
          ...petState,
          health: clamp(petState.health + 12),
          happiness: clamp(petState.happiness + 3),
        },
        success: true,
        message: "Ngủ ngon nhé!",
      };
    case "DANCE":
      return {
        petState: {
          ...petState,
          happiness: clamp(petState.happiness + 10),
          hunger: clamp(petState.hunger - 3),
          health: clamp(petState.health + 1),
        },
        success: true,
        message: `${petState.name} nhảy múa rồi!`,
      };
    case "SING":
      return {
        petState: {
          ...petState,
          happiness: clamp(petState.happiness + 8),
          health: clamp(petState.health + 1),
        },
        success: true,
        message: `${petState.name} hát vui quá!`,
      };
    default:
      return { petState, success: false, message: "Chưa chọn hoạt động." };
  }
}

export function inventoryTotal(petState) {
  return rewardItems.reduce((sum, item) => sum + (petState.inventory[item.id] || 0), 0);
}

function consumeItem(petState, itemId, transform) {
  const count = petState.inventory[itemId] || 0;
  if (count <= 0) {
    return {
      petState,
      success: false,
      message: "Học 5 câu để nhận thêm nhé!",
    };
  }

  const inventory = {
    ...petState.inventory,
    [itemId]: Math.max(0, count - 1),
  };

  return {
    petState: transform({ ...petState, inventory }),
    success: true,
    message: "Ngon quá!",
  };
}

function withExp(petState, addExp, overrides = {}) {
  let level = petState.level;
  let exp = petState.exp + addExp;
  while (exp >= 100) {
    exp -= 100;
    level += 1;
  }
  return {
    ...petState,
    ...overrides,
    level,
    exp,
  };
}
