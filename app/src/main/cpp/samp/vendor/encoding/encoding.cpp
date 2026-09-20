#include "encoding.h"
#include <cstring>
#include <cstdint>

// CP1256 (Windows-1256 Persian / Arabic) Unicode mapping table for bytes 0x80 - 0xFF
static const uint32_t cp1256_to_utf8_table[128] = {
		// 0x80 - 0x8F
		0x06B1, 0x067E, 0x201A, 0x0192, 0x201E, 0x2026, 0x2020, 0x2021, // 0x81 = Pe (پ 0x067E)
		0x02C6, 0x2030, 0x0679, 0x2039, 0x06CE, 0x0686, 0x0698, 0x0688, // 0x8D = Che (چ 0x0686), 0x8E = Zhe (ژ 0x0698)
		// 0x90 - 0x9F
		0x06AF, 0x2018, 0x2019, 0x201C, 0x201D, 0x2022, 0x2013, 0x2014, // 0x90 = Gaf (گ 0x06AF)
		0x063B, 0x2122, 0x067F, 0x203A, 0x06C9, 0x06D0, 0x06BA, 0x06CB,
		// 0xA0 - 0xAF
		0x00A0, 0x060C, 0x00A2, 0x00A3, 0x00A4, 0x00A5, 0x00A6, 0x00A7,
		0x00A8, 0x00A9, 0x061B, 0x00AB, 0x00AC, 0x00AD, 0x00AE, 0x06A9, // 0xAF = Keheh (ک 0x06A9)
		// 0xB0 - 0xBF
		0x00B0, 0x00B1, 0x00B2, 0x00B3, 0x00B4, 0x00B5, 0x00B6, 0x00B7,
		0x00B8, 0x00B9, 0x061F, 0x00BB, 0x00BC, 0x00BD, 0x00BE, 0x06C1,
		// 0xC0 - 0xC7
		0x06C1, 0x0621, 0x0622, 0x0623, 0x0624, 0x0625, 0x0626, 0x0627, // 0xC1=Hamza, 0xC2=Alef Madda, 0xC7=Alef
		// 0xC8 - 0xCF
		0x0628, 0x0629, 0x062A, 0x062B, 0x062C, 0x062D, 0x062E, 0x062F, // 0xC8=Beh, 0xC9=Teh Marbuta, 0xCA=Teh, 0xCB=Theh, 0xCC=Jeem, 0xCD=Hah, 0xCE=Khah, 0xCF=Dal
		// 0xD0 - 0xD7
		0x0630, 0x0631, 0x0632, 0x0633, 0x0634, 0x0635, 0x0636, 0x00D7, // 0xD0=Thal, 0xD1=Reh, 0xD2=Zain, 0xD3=Seen, 0xD4=Sheen, 0xD5=Sad, 0xD6=Dad
		// 0xD8 - 0xDF
		0x0637, 0x0638, 0x0639, 0x063A, 0x0640, 0x0641, 0x0642, 0x0643, // 0xD8=Tah, 0xD9=Zah, 0xDA=Ain, 0xDB=Ghain, 0xDC=Tatweel, 0xDD=Feh, 0xDE=Qaf, 0xDF=Kaf
		// 0xE0 - 0xE7
		0x0644, 0x0645, 0x0646, 0x0647, 0x0648, 0x0649, 0x064A, 0x00E0, // 0xE0=Lam, 0xE1=Meem, 0xE2=Noon, 0xE3=Heh, 0xE4=Waw, 0xE5=Alef Maksura, 0xE6=Arabic Yeh
		// 0xE8 - 0xEF
		0x064B, 0x064C, 0x064D, 0x064E, 0x064F, 0x00E8, 0x00E9, 0x00EA,
		// 0xF0 - 0xF7
		0x0650, 0x0651, 0x0652, 0x00F0, 0x00F1, 0x00F2, 0x00F3, 0x00F4,
		// 0xF8 - 0xFF
		0x00F5, 0x00F6, 0x00F7, 0x00F8, 0x00F9, 0x00FA, 0x00FB, 0x06CC  // 0xFF = Farsi Yeh (ی 0x06CC)
};

static void append_utf8(std::string& out, uint32_t codepoint) {
	if (codepoint <= 0x7F) {
		out.push_back((char)codepoint);
	} else if (codepoint <= 0x7FF) {
		out.push_back((char)(0xC0 | (codepoint >> 6)));
		out.push_back((char)(0x80 | (codepoint & 0x3F)));
	} else if (codepoint <= 0xFFFF) {
		out.push_back((char)(0xE0 | (codepoint >> 12)));
		out.push_back((char)(0x80 | ((codepoint >> 6) & 0x3F)));
		out.push_back((char)(0x80 | (codepoint & 0x3F)));
	} else {
		out.push_back((char)(0xF0 | (codepoint >> 18)));
		out.push_back((char)(0x80 | ((codepoint >> 12) & 0x3F)));
		out.push_back((char)(0x80 | ((codepoint >> 6) & 0x3F)));
		out.push_back((char)(0x80 | (codepoint & 0x3F)));
	}
}

static bool is_valid_utf8(const std::string& s) {
	size_t i = 0;
	size_t len = s.length();
	bool has_multibyte = false;
	while (i < len) {
		unsigned char c = (unsigned char)s[i];
		if (c < 0x80) {
			i++;
		} else if ((c & 0xE0) == 0xC0) {
			if (i + 1 >= len || ((unsigned char)s[i + 1] & 0xC0) != 0x80) return false;
			has_multibyte = true;
			i += 2;
		} else if ((c & 0xF0) == 0xE0) {
			if (i + 2 >= len || ((unsigned char)s[i + 1] & 0xC0) != 0x80 || ((unsigned char)s[i + 2] & 0xC0) != 0x80) return false;
			has_multibyte = true;
			i += 3;
		} else if ((c & 0xF8) == 0xF0) {
			if (i + 3 >= len || ((unsigned char)s[i + 1] & 0xC0) != 0x80 || ((unsigned char)s[i + 2] & 0xC0) != 0x80 || ((unsigned char)s[i + 3] & 0xC0) != 0x80) return false;
			has_multibyte = true;
			i += 4;
		} else {
			return false;
		}
	}
	return has_multibyte;
}

std::string Encoding::cp2utf(const std::string& s)
{
	if (is_valid_utf8(s)) {
		return s;
	}

	std::string result;
	result.reserve(s.size() * 2);
	for (unsigned char c : s) {
		if (c < 0x80) {
			result.push_back((char)c);
		} else {
			uint32_t codepoint = cp1256_to_utf8_table[c - 0x80];
			append_utf8(result, codepoint);
		}
	}
	return result;
}

std::string Encoding::utf2cp(const std::string& s)
{
	std::string result;
	size_t i = 0;
	size_t len = s.size();
	while (i < len) {
		unsigned char c = (unsigned char)s[i];
		if (c < 0x80) {
			result.push_back((char)c);
			i++;
		} else {
			uint32_t codepoint = 0;
			size_t bytes = 0;
			if ((c & 0xE0) == 0xC0) {
				codepoint = c & 0x1F;
				bytes = 2;
			} else if ((c & 0xF0) == 0xE0) {
				codepoint = c & 0x0F;
				bytes = 3;
			} else if ((c & 0xF8) == 0xF0) {
				codepoint = c & 0x07;
				bytes = 4;
			} else {
				i++;
				continue;
			}
			if (i + bytes > len) break;
			for (size_t b = 1; b < bytes; b++) {
				codepoint = (codepoint << 6) | ((unsigned char)s[i + b] & 0x3F);
			}
			i += bytes;

			if (codepoint >= 0x2000) {
				append_utf8(result, codepoint);
			} else {
				char cp_char = 0;
				for (int k = 0; k < 128; k++) {
					if (cp1256_to_utf8_table[k] == codepoint) {
						cp_char = (char)(0x80 + k);
						break;
					}
				}

				if (cp_char == 0) {
					if (codepoint == 0x064A) cp_char = (char)0xFF; // Arabic Yeh -> Farsi Yeh (0xFF)
					else if (codepoint == 0x0643) cp_char = (char)0xDF; // Arabic Kaf -> (0xDF)
					else if (codepoint == 0x067E) cp_char = (char)0x81; // Pe (0x81)
					else if (codepoint == 0x0686) cp_char = (char)0x8D; // Che (0x8D)
					else if (codepoint == 0x0698) cp_char = (char)0x8E; // Zhe (0x8E)
					else if (codepoint == 0x06AF) cp_char = (char)0x90; // Gaf (0x90)
					else cp_char = '?';
				}

				result.push_back(cp_char);
			}
		}
	}
	return result;
}

bool Encoding::convert_utf8_to_windows1251(const char* utf8, char* windows1251, size_t n)
{
	int i = 0;
	int j = 0;
	for (; i < (int)n && utf8[i] != 0; ++i) {
		char prefix = utf8[i];
		char suffix = utf8[i + 1];
		if ((prefix & 0x80) == 0) {
			windows1251[j] = (char)prefix;
			++j;
		}
		else if ((~prefix) & 0x20) {
			int first5bit = prefix & 0x1F;
			first5bit <<= 6;
			int sec6bit = suffix & 0x3F;
			int unicode_char = first5bit + sec6bit;

			if (unicode_char >= 0x410 && unicode_char <= 0x44F) {
				windows1251[j] = (char)(unicode_char - 0x350);
			}
			else if (unicode_char >= 0x80 && unicode_char <= 0xFF) {
				windows1251[j] = (char)(unicode_char);
			}
			else if (unicode_char >= 0x402 && unicode_char <= 0x403) {
				windows1251[j] = (char)(unicode_char - 0x382);
			}
			else {
				int count = sizeof(m_letters) / sizeof(Letter);
				for (int k = 0; k < count; ++k) {
					if (unicode_char == m_letters[k].unicode) {
						windows1251[j] = m_letters[k].win1251;
						goto NEXT_LETTER;
					}
				}
				// can't convert this char
				return false;
			}
			NEXT_LETTER:
			++i;
			++j;
		}
		else {
			// can't convert this chars
			return false;
		}
	}
	windows1251[j] = 0;
	return true;
}

void Encoding::convert_windows1251_to_utf8(char* windows1251, const char* utf8, unsigned int len)
{
	static const int table[128] = {

			0x82D0,    0x83D0,    0x9A80E2,  0x93D1,    0x9E80E2,  0xA680E2,  0xA080E2,  0xA180E2,
			0xAC82E2,  0xB080E2,  0x89D0,    0xB980E2,  0x8AD0,    0x8CD0,    0x8BD0,    0x8FD0,
			0x92D1,    0x9880E2,  0x9980E2,  0x9C80E2,  0x9D80E2,  0xA280E2,  0x9380E2,  0x9480E2,
			0,      0xA284E2,  0x99D1,    0xBA80E2,  0x9AD1,    0x9CD1,    0x9BD1,    0x9FD1,
			0xA0C2,    0x8ED0,    0x9ED1,    0x88D0,    0xA4C2,    0x90D2,    0xA6C2,    0xA7C2,
			0x81D0,    0xA9C2,    0x84D0,    0xABC2,    0xACC2,    0xADC2,    0xAEC2,    0x87D0,
			0xB0C2,    0xB1C2,    0x86D0,    0x96D1,    0x91D2,    0xB5C2,    0xB6C2,    0xB7C2,
			0x91D1,    0x9684E2,  0x94D1,    0xBBC2,    0x98D1,    0x85D0,    0x95D1,    0x97D1,
			0x90D0,    0x91D0,    0x92D0,    0x93D0,    0x94D0,    0x95D0,    0x96D0,    0x97D0,
			0x98D0,    0x99D0,    0x9AD0,    0x9BD0,    0x9CD0,    0x9DD0,    0x9ED0,    0x9FD0,
			0xA0D0,    0xA1D0,    0xA2D0,    0xA3D0,    0xA4D0,    0xA5D0,    0xA6D0,    0xA7D0,
			0xA8D0,    0xA9D0,    0xAAD0,    0xABD0,    0xACD0,    0xADD0,    0xAED0,    0xAFD0,
			0xB0D0,    0xB1D0,    0xB2D0,    0xB3D0,    0xB4D0,    0xB5D0,    0xB6D0,    0xB7D0,
			0xB8D0,    0xB9D0,    0xBAD0,    0xBBD0,    0xBCD0,    0xBDD0,    0xBED0,    0xBFD0,
			0x80D1,    0x81D1,    0x82D1,    0x83D1,    0x84D1,    0x85D1,    0x86D1,    0x87D1,
			0x88D1,    0x89D1,    0x8AD1,    0x8BD1,    0x8CD1,    0x8DD1,    0x8ED1,    0x8FD1

	};

	int count = 0;

	while (*utf8)
	{
		if(len && (count >= len)) break;

		if (*utf8 & 0x80)
		{
			int v = table[(int)(0x7f & *utf8++)];
			if (!v) continue;
			*windows1251++ = (char)v;
			*windows1251++ = (char)(v >> 8);
			if (v >>= 16) {
				*windows1251++ = (char)v;
			}
		}
		else
		{
			*windows1251++ = *utf8++;
		}

		count++;
	}

	*windows1251 = 0;
}