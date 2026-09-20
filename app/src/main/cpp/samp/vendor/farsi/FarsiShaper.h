#ifndef FARSI_SHAPER_H
#define FARSI_SHAPER_H

#include <string>
#include <vector>
#include <cstdint>
#include <algorithm>
#include <cctype>

class FarsiShaper {
public:
    enum JoiningType {
        NON_JOINING,
        RIGHT_JOINING,
        DUAL_JOINING
    };

    struct CharForms {
        uint32_t isolated;
        uint32_t final_form;
        uint32_t initial;
        uint32_t medial;
        JoiningType joining_type;
    };

    static inline std::vector<uint32_t> Utf8ToUtf32(const std::string& str) {
        std::vector<uint32_t> result;
        size_t i = 0;
        size_t len = str.length();
        while (i < len) {
            uint32_t cp = 0;
            unsigned char c = (unsigned char)str[i];
            if (c < 0x80) {
                cp = c;
                i += 1;
            } else if ((c & 0xE0) == 0xC0) {
                if (i + 1 < len) {
                    cp = ((c & 0x1F) << 6) | ((unsigned char)str[i + 1] & 0x3F);
                    i += 2;
                } else { i += 1; continue; }
            } else if ((c & 0xF0) == 0xE0) {
                if (i + 2 < len) {
                    cp = ((c & 0x0F) << 12) | (((unsigned char)str[i + 1] & 0x3F) << 6) | ((unsigned char)str[i + 2] & 0x3F);
                    i += 3;
                } else { i += 1; continue; }
            } else if ((c & 0xF8) == 0xF0) {
                if (i + 3 < len) {
                    cp = ((c & 0x07) << 18) | (((unsigned char)str[i + 1] & 0x3F) << 12) | (((unsigned char)str[i + 2] & 0x3F) << 6) | ((unsigned char)str[i + 3] & 0x3F);
                    i += 4;
                } else { i += 1; continue; }
            } else {
                i += 1;
                continue;
            }
            result.push_back(cp);
        }
        return result;
    }

    static inline std::string Utf32ToUtf8(const std::vector<uint32_t>& str) {
        std::string result;
        result.reserve(str.size() * 3);
        for (uint32_t cp : str) {
            if (cp <= 0x7F) {
                result.push_back((char)cp);
            } else if (cp <= 0x7FF) {
                result.push_back((char)(0xC0 | (cp >> 6)));
                result.push_back((char)(0x80 | (cp & 0x3F)));
            } else if (cp <= 0xFFFF) {
                result.push_back((char)(0xE0 | (cp >> 12)));
                result.push_back((char)(0x80 | ((cp >> 6) & 0x3F)));
                result.push_back((char)(0x80 | (cp & 0x3F)));
            } else {
                result.push_back((char)(0xF0 | (cp >> 18)));
                result.push_back((char)(0x80 | ((cp >> 12) & 0x3F)));
                result.push_back((char)(0x80 | ((cp >> 6) & 0x3F)));
                result.push_back((char)(0x80 | (cp & 0x3F)));
            }
        }
        return result;
    }

    static inline bool IsArabicPersianChar(uint32_t code) {
        if ((code >= 0x0600 && code <= 0x06FF) ||
            (code >= 0x0750 && code <= 0x077F) ||
            (code >= 0x08A0 && code <= 0x08FF) ||
            (code >= 0xFB50 && code <= 0xFDFF) ||
            (code >= 0xFE70 && code <= 0xFEFF)) {
            return true;
        }
        return false;
    }

    static inline bool HasArabicPersian(const std::string& input) {
        std::vector<uint32_t> utf32 = Utf8ToUtf32(input);
        for (uint32_t cp : utf32) {
            if (IsArabicPersianChar(cp)) return true;
        }
        return false;
    }

    static inline CharForms GetCharForms(uint32_t code) {
        switch (code) {
            case 0x0621: return { 0xFE80, 0xFE80, 0xFE80, 0xFE80, NON_JOINING };
            case 0x0622: return { 0xFE81, 0xFE82, 0xFE81, 0xFE82, RIGHT_JOINING };
            case 0x0623: return { 0xFE83, 0xFE84, 0xFE83, 0xFE84, RIGHT_JOINING };
            case 0x0624: return { 0xFE85, 0xFE86, 0xFE85, 0xFE86, RIGHT_JOINING };
            case 0x0625: return { 0xFE87, 0xFE88, 0xFE87, 0xFE88, RIGHT_JOINING };
            case 0x0626: return { 0xFE89, 0xFE8A, 0xFE8B, 0xFE8C, DUAL_JOINING };
            case 0x0627: return { 0xFE8D, 0xFE8E, 0xFE8D, 0xFE8E, RIGHT_JOINING };

            case 0x0628: return { 0xFE8F, 0xFE90, 0xFE91, 0xFE92, DUAL_JOINING };
            case 0x067E: return { 0xFB56, 0xFB57, 0xFB58, 0xFB59, DUAL_JOINING }; // Pe
            case 0x0629: return { 0xFE93, 0xFE94, 0xFE93, 0xFE94, RIGHT_JOINING };
            case 0x062A: return { 0xFE95, 0xFE96, 0xFE97, 0xFE98, DUAL_JOINING };
            case 0x062B: return { 0xFE99, 0xFE9A, 0xFE9B, 0xFE9C, DUAL_JOINING };

            case 0x062C: return { 0xFE9D, 0xFE9E, 0xFE9F, 0xFEA0, DUAL_JOINING };
            case 0x0686: return { 0xFB7A, 0xFB7B, 0xFB7C, 0xFB7D, DUAL_JOINING }; // Che
            case 0x062D: return { 0xFEA1, 0xFEA2, 0xFEA3, 0xFEA4, DUAL_JOINING };
            case 0x062E: return { 0xFEA5, 0xFEA6, 0xFEA7, 0xFEA8, DUAL_JOINING };

            case 0x062F: return { 0xFEA9, 0xFEAA, 0xFEA9, 0xFEAA, RIGHT_JOINING };
            case 0x0630: return { 0xFEAB, 0xFEAC, 0xFEAB, 0xFEAC, RIGHT_JOINING };
            case 0x0631: return { 0xFEAD, 0xFEAE, 0xFEAD, 0xFEAE, RIGHT_JOINING };
            case 0x0632: return { 0xFEAF, 0xFEB0, 0xFEAF, 0xFEB0, RIGHT_JOINING };
            case 0x0698: return { 0xFB8A, 0xFB8B, 0xFB8A, 0xFB8B, RIGHT_JOINING }; // Zhe

            case 0x0633: return { 0xFEB1, 0xFEB2, 0xFEB3, 0xFEB4, DUAL_JOINING };
            case 0x0634: return { 0xFEB5, 0xFEB6, 0xFEB7, 0xFEB8, DUAL_JOINING };
            case 0x0635: return { 0xFEB9, 0xFEBA, 0xFEBB, 0xFEBC, DUAL_JOINING };
            case 0x0636: return { 0xFEBD, 0xFEBE, 0xFEBF, 0xFEC0, DUAL_JOINING };

            case 0x0637: return { 0xFEC1, 0xFEC2, 0xFEC3, 0xFEC4, DUAL_JOINING };
            case 0x0638: return { 0xFEC5, 0xFEC6, 0xFEC7, 0xFEC8, DUAL_JOINING };
            case 0x0639: return { 0xFEC9, 0xFECA, 0xFECB, 0xFECC, DUAL_JOINING };
            case 0x063A: return { 0xFECD, 0xFECE, 0xFECF, 0xFED0, DUAL_JOINING };

            case 0x0641: return { 0xFED1, 0xFED2, 0xFED3, 0xFED4, DUAL_JOINING };
            case 0x0642: return { 0xFED5, 0xFED6, 0xFED7, 0xFED8, DUAL_JOINING };
            case 0x0643: return { 0xFED9, 0xFEDA, 0xFEDB, 0xFEDC, DUAL_JOINING };
            case 0x06A9: return { 0xFB8E, 0xFB8F, 0xFB90, 0xFB91, DUAL_JOINING }; // Keheh (ک)
            case 0x06AF: return { 0xFB92, 0xFB93, 0xFB94, 0xFB95, DUAL_JOINING }; // Gaf (گ)

            case 0x0644: return { 0xFEDD, 0xFEDE, 0xFEDF, 0xFEE0, DUAL_JOINING };
            case 0x0645: return { 0xFEE1, 0xFEE2, 0xFEE3, 0xFEE4, DUAL_JOINING };
            case 0x0646: return { 0xFEE5, 0xFEE6, 0xFEE7, 0xFEE8, DUAL_JOINING };
            case 0x0647: return { 0xFEE9, 0xFEEA, 0xFEEB, 0xFEEC, DUAL_JOINING };
            case 0x0648: return { 0xFEED, 0xFEEE, 0xFEED, 0xFEEE, RIGHT_JOINING };

            case 0x0649: return { 0xFEEF, 0xFEF0, 0xFEEF, 0xFEF0, RIGHT_JOINING };
            case 0x064A: return { 0xFEF1, 0xFEF2, 0xFEF3, 0xFEF4, DUAL_JOINING };
            case 0x06CC: return { 0xFBFC, 0xFBFD, 0xFBFE, 0xFBFF, DUAL_JOINING }; // Farsi Yeh (ی)

            case 0x0640: return { 0x0640, 0x0640, 0x0640, 0x0640, DUAL_JOINING };

            default:
                return { code, code, code, code, NON_JOINING };
        }
    }

    static inline uint32_t GetMirroredChar(uint32_t code) {
        switch (code) {
            case '(': return ')';
            case ')': return '(';
            case '[': return ']';
            case ']': return '[';
            case '{': return '}';
            case '}': return '{';
            case '<': return '>';
            case '>': return '<';
            case 0x061F: return 0x061F;
            default: return code;
        }
    }

    struct RunSegment {
        enum Type { COLOR_TAG, RTL_TEXT, LTR_TEXT };
        Type type;
        std::string text;
    };

    static inline std::string Shape(const std::string& input) {
        if (!HasArabicPersian(input)) {
            return input;
        }

        std::vector<RunSegment> segments;
        size_t i = 0;
        size_t len = input.length();

        std::string current_text;

        while (i < len) {
            if (input[i] == '{' && (i + 7 < len) && input[i + 7] == '}') {
                bool isHex = true;
                for (size_t h = 1; h <= 6; ++h) {
                    if (!isxdigit((unsigned char)input[i + h])) {
                        isHex = false;
                        break;
                    }
                }
                if (isHex) {
                    if (!current_text.empty()) {
                        segments.push_back({ RunSegment::RTL_TEXT, current_text });
                        current_text.clear();
                    }
                    segments.push_back({ RunSegment::COLOR_TAG, input.substr(i, 8) });
                    i += 8;
                    continue;
                }
            }
            current_text.push_back(input[i]);
            i++;
        }
        if (!current_text.empty()) {
            segments.push_back({ RunSegment::RTL_TEXT, current_text });
        }

        std::string output;

        for (const auto& seg : segments) {
            if (seg.type == RunSegment::COLOR_TAG) {
                output += seg.text;
                continue;
            }

            std::vector<uint32_t> utf32 = Utf8ToUtf32(seg.text);
            size_t n = utf32.size();
            if (n == 0) continue;

            std::vector<uint32_t> shaped(n);

            for (size_t idx = 0; idx < n; ++idx) {
                uint32_t cur = utf32[idx];

                if (cur == 0x0644 && idx + 1 < n) {
                    uint32_t next = utf32[idx + 1];
                    uint32_t lam_alef_lig = 0;

                    if (next == 0x0627) lam_alef_lig = 0xFEFB;
                    else if (next == 0x0622) lam_alef_lig = 0xFEF5;
                    else if (next == 0x0623) lam_alef_lig = 0xFEF7;
                    else if (next == 0x0625) lam_alef_lig = 0xFEF9;

                    if (lam_alef_lig != 0) {
                        bool prev_connects = false;
                        if (idx > 0) {
                            CharForms prev_forms = GetCharForms(utf32[idx - 1]);
                            if (prev_forms.joining_type == DUAL_JOINING) prev_connects = true;
                        }
                        if (prev_connects) lam_alef_lig += 1;

                        shaped[idx] = lam_alef_lig;
                        shaped[idx + 1] = 0xFFFF;
                        idx++;
                        continue;
                    }
                }

                CharForms forms = GetCharForms(cur);
                if (forms.joining_type == NON_JOINING && !IsArabicPersianChar(cur)) {
                    shaped[idx] = cur;
                    continue;
                }

                bool prev_connects = false;
                if (idx > 0) {
                    CharForms prev_forms = GetCharForms(utf32[idx - 1]);
                    if (prev_forms.joining_type == DUAL_JOINING) {
                        prev_connects = true;
                    }
                }

                bool next_connects = false;
                if (idx + 1 < n) {
                    CharForms next_forms = GetCharForms(utf32[idx + 1]);
                    if (next_forms.joining_type == DUAL_JOINING || next_forms.joining_type == RIGHT_JOINING) {
                        next_connects = true;
                    }
                }

                if (forms.joining_type == RIGHT_JOINING) {
                    shaped[idx] = prev_connects ? forms.final_form : forms.isolated;
                } else if (forms.joining_type == DUAL_JOINING) {
                    if (prev_connects && next_connects) shaped[idx] = forms.medial;
                    else if (prev_connects) shaped[idx] = forms.final_form;
                    else if (next_connects) shaped[idx] = forms.initial;
                    else shaped[idx] = forms.isolated;
                } else {
                    shaped[idx] = forms.isolated;
                }
            }

            std::vector<uint32_t> clean_shaped;
            clean_shaped.reserve(n);
            for (uint32_t c : shaped) {
                if (c != 0xFFFF) clean_shaped.push_back(c);
            }

            std::vector<uint32_t> reordered;
            reordered.reserve(clean_shaped.size());

            size_t run_start = 0;
            size_t c_len = clean_shaped.size();

            while (run_start < c_len) {
                bool is_arabic_run = false;
                size_t run_end = run_start;

                while (run_end < c_len) {
                    uint32_t cp = clean_shaped[run_end];
                    bool is_ar = IsArabicPersianChar(cp) || cp == ' ' || cp == '?' || cp == '!' || cp == ':' || cp == '(' || cp == ')' || cp == '[' || cp == ']';
                    if (run_end == run_start) {
                        is_arabic_run = IsArabicPersianChar(cp);
                    }
                    if (is_arabic_run && !is_ar) {
                        break;
                    }
                    if (!is_arabic_run && IsArabicPersianChar(cp)) {
                        break;
                    }
                    run_end++;
                }

                if (is_arabic_run) {
                    for (size_t k = run_end; k > run_start; --k) {
                        reordered.push_back(GetMirroredChar(clean_shaped[k - 1]));
                    }
                } else {
                    for (size_t k = run_start; k < run_end; ++k) {
                        reordered.push_back(clean_shaped[k]);
                    }
                }
                run_start = run_end;
            }

            output += Utf32ToUtf8(reordered);
        }

        return output;
    }
};

#endif // FARSI_SHAPER_H
