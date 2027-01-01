# Les titres des cartes, en minuscules.
ecrit=lambda t:t[0]+t[1:].lower()
def titre(t): # LE DUEL -> Le duel
    return "L’"+t[2:].lower() if t.startswith("L’") else "À l’envers" if t.startswith("À") else ecrit(t)
