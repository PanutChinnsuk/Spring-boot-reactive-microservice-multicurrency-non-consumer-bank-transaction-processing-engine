
## Current Transfer Features

---

#### 1. Common Case: Same Currency Transfer

Supports all currencies, e.g., THB, CAD, and USD, as long as both accounts have the same currency.

![Same Currency Transfer](../../draws/img/transfercase/AtoB.jpg)

---

#### 2. Common Case: Multi-Leg Same Currency Transfer

Supports all currencies, e.g., THB, CAD, and USD, as long as all participating accounts have the same currency. <br>
No limit on the number of accounts that can participate in the same direction.

![Same Currency Transfer](../../draws/img/transfercase/ABtoC.jpg)

Includes the following scenario:

![Same Currency Transfer](../../draws/img/transfercase/AtoBC.jpg)

---

#### 3. Common Case: Nested Multi-Leg Same Currency Transfer

Supports all currencies, e.g., THB, CAD, and USD, as long as all participating accounts have the same currency. <br>
No limit on the number of nested accounts connected beforehand.

![Same Currency Transfer](../../draws/img/transfercase/XtoBAtoC.jpg)

---

#### 4. Common Case: Chained Multi-Leg Same Currency Transfer

Supports all currencies, e.g., THB, CAD, and USD, as long as all participating accounts have the same currency. <br>
No limit on the number of accounts connected in the subsequent chain.

![Same Currency Transfer](../../draws/img/transfercase/ABtoCtoD.jpg)

---

#### 5. Common Case: Nested Chained Multi-Leg Same Currency Transfer

Supports all currencies, e.g., THB, CAD, and USD, as long as all participating accounts have the same currency. <br>
No limit on the number of accounts connected before or after the main transfer flow.

![Same Currency Transfer](../../draws/img/transfercase/XtoBAtoCtoD.jpg)

---

#### 6. Rare Case: Multi-Path Same Currency Transfer

Supports all currencies, e.g., THB, CAD, and USD, as long as all participating accounts have the same currency. <br>
No limit on the number of accounts connected beforehand, afterward, or in between.

![Same Currency Transfer](../../draws/img/transfercase/ManyToManySameCurrencyRareCase.jpg)

---

#### 7. Common Case: Foreign to Base Transfer

Supports one foreign currency side and one base currency side.

![Foreign Currency Transfer](../../draws/img/transfercase/FxAtoB.jpg)

---

#### 8. Common Case: Base to Foreign Transfer

Supports one base currency side and one foreign currency side.

![Foreign Currency Transfer](../../draws/img/transfercase/FxBtoA.jpg)

---

#### 9. Common Case: Multi-Leg Many Foreign to Base Transfer

Supports multiple foreign currency accounts and one base currency account. <br>
No limit on the number of accounts on the foreign currency side.

![Foreign Currency Transfer](../../draws/img/transfercase/FxForeignToBaseNestedMultileg.jpg)

---

#### 10. Common Case: Multi-Leg Many Foreign to Many Base Transfer

Supports multiple foreign currency accounts and multiple base currency accounts. <br>
No limit on the number of accounts on either the foreign currency side or the base currency side.

![Foreign Currency Transfer](../../draws/img/transfercase/FxForeignsToBasesNestedMultileg.jpg)

---

#### 11. Rare Case: Multi-Leg Chained Many Foreign to Many Base Transfer

Supports multiple foreign currency accounts and multiple base currency accounts. <br>
No limit on the number of accounts on either side or on the number of chained accounts on the base currency side.

![Foreign Currency Transfer](../../draws/img/transfercase/FxRareCaseForeignToBaseToBase.jpg)

---

#### 12. Rare Case: Multi-Leg Nested Chained Many Foreign to Many Base Transfer

Supports multiple foreign currency accounts and multiple base currency accounts. <br>
No limit on the number of accounts on either side or on the number of chained accounts on the base currency side.

![Foreign Currency Transfer](../../draws/img/transfercase/FxRareCaseForeignToBaseToForeignToBase.jpg)

This also includes the following scenarios:

![Foreign Currency Transfer](../../draws/img/transfercase/FxRareCaseForeignToBaseToForeignToBaseToForeign.jpg)

![Foreign Currency Transfer](../../draws/img/transfercase/RareCaseManyToManyToManyToOneMultileg.jpg)

---

#### 13. Common Case: Multi-Leg Many Base to Many Foreign Transfer

Supports multiple base currency accounts and multiple foreign currency accounts. <br>
No limit on the number of accounts on either side.

![Base To Foreign Currency Transfer](../../draws/img/transfercase/NestedBaseToManyForeigns.jpg)

This also includes the following scenario:

![Base To Foreign Currency Transfer](../../draws/img/transfercase/NestedBaseToManyForeigns2.jpg)

---

#### 14. Rare Case: Multi-Leg Chained Many Base to Many Foreign Transfer

Supports multiple base currency accounts and multiple foreign currency accounts. <br>
No limit on the number of accounts on either side or on the number of chained accounts.

![Base To Foreign Currency Transfer](../../draws/img/transfercase/NestedBaseToManyForeigns3.jpg)

---

#### 15. Other Foreign/Base cases

Supports multiple base currency accounts and multiple foreign currency accounts. <br>
No limit on the number of accounts on either side. 
Such as:

![Other Currency Transfer](../../draws/img/transfercase/BaseToManyForeignGroup1.jpg)

![Other Currency Transfer](../../draws/img/transfercase/BaseToManyForeignGroup2.jpg)

---

#### 16. Common Case: Foreign to Foreign
Supports two foreign accounts, both must not be base currency, and must not have the same currency.

![Foreign To Foreign Currency Transfer](../../draws/img/transfercase/ForeignToForeign.jpg)

---

#### 17. Common Case: Multi-Leg Many Foreign to Foreign
Supports multiple foreign currency accounts and one foreign currency account. <br>
No limit on the number of accounts on many foreign side.

![Foreign To Foreign Currency Transfer](../../draws/img/transfercase/FxToFxMultileg1.jpg)

---

#### 18. Common Case: Multi-Leg Many Foreign to Many Foreign
Supports multiple foreign currency accounts on both side. <br>
No limit on the number of accounts on either side.

![Foreign To Foreign Currency Transfer](../../draws/img/transfercase/FxToFxMultileg2.jpg)

---

#### 19. Rare Case: Multi-Leg Nested Chained Many Foreign to Many Foreign
Supports multiple foreign currency accounts on both side. <br>
No limit on the number of accounts on either side or on the number of chained accounts.

![Foreign To Foreign Currency Transfer](../../draws/img/transfercase/FxToFxMultileg3.jpg)

---

> **[To Table of Contents](../../README.md)**