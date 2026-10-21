import csv
import re
import sys

import chess
import chess.pgn

def coleccion_de(evento):
    m = re.match(r"Tactics-(\d+), Unit-(\d+)", evento)
    if not m:
        return None
    return f"Táctica {int(m.group(1))}, unidad {int(m.group(2))}"

def temas_de(tablero_inicial, jugadas, termina_en_mate):
    propias = (len(jugadas) + 1) // 2
    temas = []
    if termina_en_mate:
        temas.append({1: "mate_en_1", 2: "mate_en_2", 3: "mate_en_3"}.get(propias, "mate_largo"))
    else:
        temas.append("ventaja")
    if any(j.promotion for j in jugadas[0::2]):
        temas.append("promocion")
    if len(tablero_inicial.piece_map()) <= 7:
        temas.append("final")
    return temas

def rating_de(jugadas, termina_en_mate):
    propias = (len(jugadas) + 1) // 2
    rating = 1000 + 150 * (propias - 1) + (0 if termina_en_mate else 100)
    return max(600, min(2400, rating))

def main(origen, destino):
    filas = []
    vistos = set()  # (coleccion, fen, solucion)
    orden = {}
    with open(origen, encoding="latin-1") as f:
        while True:
            partida = chess.pgn.read_game(f)
            if partida is None:
                break
            coleccion = coleccion_de(partida.headers.get("Event", ""))
            if coleccion is None or "FEN" not in partida.headers:
                continue
            tablero = partida.board()
            jugadas = list(partida.mainline_moves())
            if not jugadas:
                continue
            fen = tablero.fen()
            solucion = " ".join(j.uci() for j in jugadas)
            clave = (coleccion, fen, solucion)
            if clave in vistos:
                continue
            vistos.add(clave)
            final = tablero.copy()
            for j in jugadas:
                final.push(j)
            mate = final.is_checkmate()
            orden[coleccion] = orden.get(coleccion, 0) + 1
            filas.append([coleccion, orden[coleccion], partida.headers["Event"], fen, solucion,
                          rating_de(jugadas, mate), " ".join(temas_de(tablero, jugadas, mate))])

    with open(destino, "w", encoding="utf-8", newline="") as f:
        w = csv.writer(f, delimiter=";")
        w.writerow(["coleccion", "orden", "fuente", "fen", "solucion", "rating", "temas"])
        w.writerows(filas)
    print(f"{len(filas)} filas, {len(set(f[3] + f[4] for f in filas))} puzzles distintos, "
          f"{len(orden)} colecciones")

if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
